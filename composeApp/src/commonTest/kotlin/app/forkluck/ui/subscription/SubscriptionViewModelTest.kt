package app.forkluck.ui.subscription

import app.forkluck.MainDispatcherTestCase
import app.cash.turbine.test
import app.forkluck.awaitMatching
import app.forkluck.core.subscriptions.EntitlementState
import app.forkluck.core.subscriptions.ManageOutcome
import app.forkluck.core.subscriptions.PaywallOffering
import app.forkluck.core.subscriptions.PurchaseOutcome
import app.forkluck.core.subscriptions.PurchaseService
import app.forkluck.core.subscriptions.RestoreOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SubscriptionViewModelTest : MainDispatcherTestCase() {

    @Test
    fun softPaywallArrivesAfterTheThirdSuccessfulSearch() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService())

        viewModel.onSuccessfulSearch(1)
        viewModel.onSuccessfulSearch(2)
        viewModel.onSuccessfulSearch(3)

        viewModel.state.test {
            val state = awaitMatching { it.paywall == PaywallKind.Soft }
            assertEquals(PaywallKind.Soft, state.paywall)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun repeatedTokensDoNotRecountSearches() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService())

        viewModel.onSuccessfulSearch(1)
        viewModel.onSuccessfulSearch(1)
        viewModel.onSuccessfulSearch(1)

        assertNull(viewModel.state.value.paywall)
    }

    @Test
    fun freeTierAllowsThreeReQueriesThenRaisesTheHardPaywall() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService())

        assertTrue(viewModel.tryConsumeRegeneration())
        assertTrue(viewModel.tryConsumeRegeneration())
        assertTrue(viewModel.tryConsumeRegeneration())
        assertFalse(viewModel.tryConsumeRegeneration())

        assertEquals(PaywallKind.Hard, viewModel.state.value.paywall)
    }

    @Test
    fun proSkipsBothPaywalls() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService(initial = EntitlementState.Pro))

        repeat(3) { viewModel.onSuccessfulSearch(it + 1) }
        repeat(10) { assertTrue(viewModel.tryConsumeRegeneration()) }

        viewModel.state.test {
            val state = awaitMatching { it.entitlement == EntitlementState.Pro }
            assertNull(state.paywall)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun purchaseClosesThePaywallAndFlipsEntitlement() = runTest(dispatcher) {
        val service = FakePurchaseService(purchaseOutcome = PurchaseOutcome.Purchased)
        val viewModel = SubscriptionViewModel(service)
        viewModel.onSuccessfulSearch(1)
        viewModel.onSuccessfulSearch(2)
        viewModel.onSuccessfulSearch(3)
        assertEquals(PaywallKind.Soft, viewModel.state.value.paywall)

        viewModel.onPurchase()

        viewModel.state.test {
            val state = awaitMatching { it.entitlement == EntitlementState.Pro && it.paywall == null }
            assertFalse(state.isPurchasing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun unavailableStoreSurfacesAnExplicitMessage() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService(purchaseOutcome = PurchaseOutcome.Unavailable))

        viewModel.onPurchase()

        viewModel.state.test {
            val state = awaitMatching { it.message != null }
            assertTrue(state.message!!.contains("store", ignoreCase = true))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun restoreAndManageExposeTheirOutcomes() = runTest(dispatcher) {
        val restoreService = FakePurchaseService(restoreOutcome = RestoreOutcome.Restored)
        val restoring = SubscriptionViewModel(restoreService)
        restoring.onRestore()
        restoring.state.test {
            awaitMatching { it.message == "Purchases restored." }
            cancelAndIgnoreRemainingEvents()
        }

        val manageService = FakePurchaseService(
            manage = ManageOutcome.Open("https://example.test/manage"),
        )
        val managing = SubscriptionViewModel(manageService)
        managing.onManage()
        managing.state.test {
            val state = awaitMatching { it.manageUrl != null }
            assertEquals("https://example.test/manage", state.manageUrl)
            managing.onManageUrlOpened()
            assertNull(awaitMatching { it.manageUrl == null }.manageUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun dismissingClearsThePaywall() = runTest(dispatcher) {
        val viewModel = SubscriptionViewModel(FakePurchaseService())
        viewModel.onSuccessfulSearch(1)
        viewModel.onSuccessfulSearch(2)
        viewModel.onSuccessfulSearch(3)
        assertEquals(PaywallKind.Soft, viewModel.state.value.paywall)

        viewModel.onPaywallDismissed()

        assertNull(viewModel.state.value.paywall)
    }
}

private class FakePurchaseService(
    initial: EntitlementState = EntitlementState.Free,
    private val purchaseOutcome: PurchaseOutcome = PurchaseOutcome.Unavailable,
    private val restoreOutcome: RestoreOutcome = RestoreOutcome.Unavailable,
    private val manage: ManageOutcome = ManageOutcome.Unavailable,
) : PurchaseService {

    private val entitlementState = MutableStateFlow(initial)
    private val offeringState = MutableStateFlow(
        PaywallOffering(priceLabel = "$4.99", periodLabel = "per month", productId = "pro_monthly"),
    )

    override val entitlement: StateFlow<EntitlementState> = entitlementState.asStateFlow()

    override val offering: StateFlow<PaywallOffering?> = offeringState.asStateFlow()

    override suspend fun refresh() = Unit

    override suspend fun purchase(): PurchaseOutcome {
        if (purchaseOutcome == PurchaseOutcome.Purchased) {
            entitlementState.value = EntitlementState.Pro
        }
        return purchaseOutcome
    }

    override suspend fun restore(): RestoreOutcome {
        if (restoreOutcome == RestoreOutcome.Restored) {
            entitlementState.value = EntitlementState.Pro
        }
        return restoreOutcome
    }

    override suspend fun manageSubscription(): ManageOutcome = manage
}
