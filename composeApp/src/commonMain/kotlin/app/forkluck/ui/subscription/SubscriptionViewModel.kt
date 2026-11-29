package app.forkluck.ui.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.subscriptions.EntitlementState
import app.forkluck.core.subscriptions.ManageOutcome
import app.forkluck.core.subscriptions.PaywallOffering
import app.forkluck.core.subscriptions.PurchaseOutcome
import app.forkluck.core.subscriptions.PurchaseService
import app.forkluck.core.subscriptions.RestoreOutcome
import app.forkluck.platform.currentEpochDayUtc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PaywallKind {
    /** Nudge after the third successful search; dismissible and non-blocking. */
    Soft,

    /** Raised when a Pro-gated re-query is attempted past the free daily allowance. */
    Hard,
}

data class SubscriptionUiState(
    val entitlement: EntitlementState = EntitlementState.Unknown,
    val offering: PaywallOffering? = null,
    val paywall: PaywallKind? = null,
    val isPurchasing: Boolean = false,
    val message: String? = null,
    val manageUrl: String? = null,
)

/**
 * The single subscription authority the app observes. It is registered as an app-scoped Koin
 * singleton so Decide and Settings see the same entitlement, paywall and quotas.
 *
 * Free tier: three "show me two more" re-queries per UTC day; the first pair for any craving is
 * never gated. The daily counter lives in memory until persistence lands with SQLDelight.
 */
class SubscriptionViewModel(
    private val purchases: PurchaseService,
) : ViewModel() {

    private val _state = MutableStateFlow(SubscriptionUiState())
    val state: StateFlow<SubscriptionUiState> = _state.asStateFlow()

    private var successfulSearches = 0
    private var softPaywallShown = false
    private var lastSearchToken = -1
    private var quotaDay = currentEpochDayUtc()
    private var regenerationsToday = 0

    init {
        viewModelScope.launch {
            purchases.entitlement.collect { entitlement ->
                _state.update { it.copy(entitlement = entitlement) }
            }
        }
        viewModelScope.launch {
            purchases.offering.collect { offering ->
                _state.update { it.copy(offering = offering) }
            }
        }
        viewModelScope.launch {
            purchases.refresh()
        }
    }

    /**
     * Called once per successful explicit search (token guards against re-counting when the screen
     * is recomposed after returning from another destination).
     */
    fun onSuccessfulSearch(token: Int) {
        if (token <= lastSearchToken) return
        lastSearchToken = token
        if (_state.value.entitlement == EntitlementState.Pro) return

        successfulSearches += 1
        if (successfulSearches >= SoftPaywallAfterSearches && !softPaywallShown) {
            softPaywallShown = true
            _state.update { it.copy(paywall = PaywallKind.Soft) }
        }
    }

    /**
     * Returns true when the re-query may proceed. Pro is always true; free consumes one of three
     * daily re-queries, and the fourth attempt raises the hard paywall.
     */
    fun tryConsumeRegeneration(): Boolean {
        if (_state.value.entitlement == EntitlementState.Pro) return true

        ensureQuotaDay()
        if (regenerationsToday >= FreeRegenerationsPerDay) {
            _state.update { it.copy(paywall = PaywallKind.Hard) }
            return false
        }

        regenerationsToday += 1
        return true
    }

    fun onPaywallDismissed() {
        _state.update { it.copy(paywall = null, message = null) }
    }

    fun onPurchase() {
        if (_state.value.isPurchasing) return

        viewModelScope.launch {
            _state.update { it.copy(isPurchasing = true, message = null) }
            val outcome = purchases.purchase()
            _state.update {
                it.copy(
                    isPurchasing = false,
                    paywall = if (outcome == PurchaseOutcome.Purchased) null else it.paywall,
                    message = when (outcome) {
                        PurchaseOutcome.Purchased -> null
                        PurchaseOutcome.Cancelled -> null
                        PurchaseOutcome.Unavailable -> UnavailableStoreMessage
                        PurchaseOutcome.Failed -> "That didn't go through. Try again."
                    },
                )
            }
        }
    }

    fun onRestore() {
        viewModelScope.launch {
            _state.update { it.copy(message = null) }
            val outcome = purchases.restore()
            _state.update {
                it.copy(
                    message = when (outcome) {
                        RestoreOutcome.Restored -> "Purchases restored."
                        RestoreOutcome.NothingToRestore -> "Nothing to restore."
                        RestoreOutcome.Unavailable -> UnavailableStoreMessage
                    },
                )
            }
        }
    }

    fun onManage() {
        viewModelScope.launch {
            _state.update { it.copy(message = null) }
            when (val outcome = purchases.manageSubscription()) {
                is ManageOutcome.Open -> _state.update { it.copy(manageUrl = outcome.url) }
                ManageOutcome.Unavailable ->
                    _state.update { it.copy(message = "No subscription to manage.") }
            }
        }
    }

    fun onManageUrlOpened() {
        _state.update { it.copy(manageUrl = null) }
    }

    fun onMessageDismissed() {
        _state.update { it.copy(message = null) }
    }

    private fun ensureQuotaDay() {
        val today = currentEpochDayUtc()
        if (today != quotaDay) {
            quotaDay = today
            regenerationsToday = 0
        }
    }

    private companion object {
        const val SoftPaywallAfterSearches = 3
        const val FreeRegenerationsPerDay = 3
        const val UnavailableStoreMessage = "The store isn't connected in this build."
    }
}
