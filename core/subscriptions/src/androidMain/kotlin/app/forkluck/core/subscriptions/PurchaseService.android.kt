package app.forkluck.core.subscriptions

import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.PurchasesDelegate
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitOfferings
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.Offerings
import com.revenuecat.purchases.kmp.models.Package
import com.revenuecat.purchases.kmp.models.PackageType
import com.revenuecat.purchases.kmp.models.Period
import com.revenuecat.purchases.kmp.models.PeriodUnit
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.PurchasesException
import com.revenuecat.purchases.kmp.models.PurchasesTransactionException
import com.revenuecat.purchases.kmp.models.StoreProduct
import com.revenuecat.purchases.kmp.models.StoreTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual fun createPurchaseService(configuration: SubscriptionConfiguration): PurchaseService =
    RevenueCatPurchaseService(configuration)

/**
 * RevenueCat-backed service for Android, using RevenueCat's KMP SDK. The SDK configures itself from
 * the application context, so no Activity is needed here; purchases still present the Play sheet.
 */
internal class RevenueCatPurchaseService(
    private val configuration: SubscriptionConfiguration,
) : PurchaseService {

    private val entitlementState = MutableStateFlow(EntitlementState.Unknown)
    private val offeringState = MutableStateFlow<PaywallOffering?>(null)

    private var cachedPackage: Package? = null

    private val client: Purchases = run {
        val instance = if (Purchases.isConfigured) {
            Purchases.sharedInstance
        } else {
            val builder = PurchasesConfiguration.Builder(configuration.apiKey)
            configuration.appUserId?.let { builder.appUserId = it }
            Purchases.configure(builder.build())
        }

        instance.delegate = object : PurchasesDelegate {
            override fun onPurchasePromoProduct(
                product: StoreProduct,
                startPurchase: (
                    onError: (error: PurchasesError, userCancelled: Boolean) -> Unit,
                    onSuccess: (storeTransaction: StoreTransaction, customerInfo: CustomerInfo) -> Unit,
                ) -> Unit,
            ) {
                // App Store promotional purchases are out of scope for this MVP.
            }

            override fun onCustomerInfoUpdated(customerInfo: CustomerInfo) {
                entitlementState.value = customerInfo.toEntitlementState()
            }
        }

        instance
    }

    override val entitlement: StateFlow<EntitlementState> = entitlementState.asStateFlow()

    override val offering: StateFlow<PaywallOffering?> = offeringState.asStateFlow()

    override suspend fun refresh() {
        try {
            entitlementState.value = client.awaitCustomerInfo().toEntitlementState()
        } catch (_: PurchasesException) {
            // Keep the last known state; Unknown/Free both mean not Pro.
        }

        try {
            val mapped = client.awaitOfferings().toPaywallOffering()
            offeringState.value = mapped?.ui
            cachedPackage = mapped?.packageReference
        } catch (_: PurchasesException) {
            // Pricing stays unknown; the paywall says so.
        }
    }

    override suspend fun purchase(): PurchaseOutcome {
        val packageToPurchase = cachedPackage ?: fetchPackage() ?: return PurchaseOutcome.Unavailable

        return try {
            val result = client.awaitPurchase(packageToPurchase)
            entitlementState.value = result.customerInfo.toEntitlementState()
            PurchaseOutcome.Purchased
        } catch (exception: PurchasesTransactionException) {
            if (exception.userCancelled) PurchaseOutcome.Cancelled else PurchaseOutcome.Failed
        } catch (_: PurchasesException) {
            PurchaseOutcome.Failed
        }
    }

    override suspend fun restore(): RestoreOutcome {
        return try {
            entitlementState.value = client.awaitRestore().toEntitlementState()
            if (entitlementState.value == EntitlementState.Pro) {
                RestoreOutcome.Restored
            } else {
                RestoreOutcome.NothingToRestore
            }
        } catch (_: PurchasesException) {
            RestoreOutcome.Unavailable
        }
    }

    override suspend fun manageSubscription(): ManageOutcome {
        val url = try {
            client.awaitCustomerInfo().managementUrlString
        } catch (_: PurchasesException) {
            null
        }

        return if (url.isNullOrBlank()) ManageOutcome.Unavailable else ManageOutcome.Open(url)
    }

    private suspend fun fetchPackage(): Package? {
        val mapped = try {
            client.awaitOfferings().toPaywallOffering()
        } catch (_: PurchasesException) {
            return null
        }
        offeringState.value = mapped?.ui
        cachedPackage = mapped?.packageReference
        return cachedPackage
    }

    private fun CustomerInfo.toEntitlementState(): EntitlementState =
        if (entitlements[configuration.entitlementIdentifier]?.isActive == true) {
            EntitlementState.Pro
        } else {
            EntitlementState.Free
        }
}

/**
 * A [PaywallOffering] is a UI value; the package itself is needed to start the purchase, so the
 * internal mapping keeps it alongside.
 */
internal data class MappedOffering(
    val ui: PaywallOffering,
    val packageReference: Package,
)

private fun Offerings.toPaywallOffering(): MappedOffering? {
    val current = current ?: return null
    val packageToUse = current.monthly
        ?: current.annual
        ?: current.availablePackages.firstOrNull()
        ?: return null

    return MappedOffering(
        ui = PaywallOffering(
            priceLabel = packageToUse.storeProduct.price.formatted,
            periodLabel = packageToUse.periodLabel(),
            productId = packageToUse.storeProduct.id,
        ),
        packageReference = packageToUse,
    )
}

private fun Package.periodLabel(): String = when (packageType) {
    PackageType.MONTHLY -> "per month"
    PackageType.ANNUAL -> "per year"
    PackageType.WEEKLY -> "per week"
    PackageType.TWO_MONTH -> "every 2 months"
    PackageType.THREE_MONTH -> "every 3 months"
    PackageType.SIX_MONTH -> "every 6 months"
    PackageType.LIFETIME -> "one-time"
    PackageType.CUSTOM, PackageType.UNKNOWN -> storeProduct.period?.label().orEmpty()
}

private fun Period.label(): String = when (unit) {
    PeriodUnit.DAY -> if (value == 1) "per day" else "every $value days"
    PeriodUnit.WEEK -> if (value == 1) "per week" else "every $value weeks"
    PeriodUnit.MONTH -> if (value == 1) "per month" else "every $value months"
    PeriodUnit.YEAR -> if (value == 1) "per year" else "every $value years"
    PeriodUnit.UNKNOWN -> ""
}
