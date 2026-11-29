package app.forkluck.core.subscriptions

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Observable entitlement. Unknown is the state before the store has answered; gating treats it as
 * not-Pro.
 */
enum class EntitlementState {
    Unknown,
    Free,
    Pro,
}

/** What the store says a purchase would cost, ready for the paywall's price/period line. */
data class PaywallOffering(
    val priceLabel: String,
    val periodLabel: String,
    val productId: String,
)

enum class PurchaseOutcome {
    Purchased,
    Cancelled,
    Unavailable,
    Failed,
}

enum class RestoreOutcome {
    Restored,
    NothingToRestore,
    Unavailable,
}

sealed interface ManageOutcome {

    /** The store has a management URL for this user; the UI opens it externally. */
    data class Open(val url: String) : ManageOutcome

    data object Unavailable : ManageOutcome
}

/**
 * The store boundary. Android is backed by RevenueCat through [createPurchaseService]; the iOS
 * actual is explicit about the store not being wired yet.
 */
interface PurchaseService {

    val entitlement: StateFlow<EntitlementState>

    val offering: StateFlow<PaywallOffering?>

    /** Fetches customer info and the current offering. Safe to call repeatedly. */
    suspend fun refresh()

    suspend fun purchase(): PurchaseOutcome

    suspend fun restore(): RestoreOutcome

    suspend fun manageSubscription(): ManageOutcome
}

/** Platform factory: the actual owns SDK configuration for its platform. */
expect fun createPurchaseService(configuration: SubscriptionConfiguration): PurchaseService

/**
 * Explicit "store not configured" implementation. Reports Free (the safe non-Pro default), exposes
 * no offering, and answers every action with Unavailable so the UI can say so.
 */
class UnavailablePurchaseService : PurchaseService {

    private val entitlementState = MutableStateFlow(EntitlementState.Free)
    private val offeringState = MutableStateFlow<PaywallOffering?>(null)

    override val entitlement: StateFlow<EntitlementState> = entitlementState.asStateFlow()

    override val offering: StateFlow<PaywallOffering?> = offeringState.asStateFlow()

    override suspend fun refresh() = Unit

    override suspend fun purchase(): PurchaseOutcome = PurchaseOutcome.Unavailable

    override suspend fun restore(): RestoreOutcome = RestoreOutcome.Unavailable

    override suspend fun manageSubscription(): ManageOutcome = ManageOutcome.Unavailable
}
