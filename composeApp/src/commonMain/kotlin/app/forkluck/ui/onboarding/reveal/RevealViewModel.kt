package app.forkluck.ui.onboarding.reveal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.RecipeSearchResult
import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.TwoVariants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RevealStage {
    /** The payoff: a real pair, before any account is requested. */
    Pair,

    /** The dinner-time nudge ask, folded into the reveal frame. */
    NotificationAsk,

    /** Preferences written; the graph navigates to Decide. */
    Complete,
}

data class RevealUiState(
    val stage: RevealStage = RevealStage.Pair,
    val pair: TwoVariants? = null,
    val isLoading: Boolean = true,
    val failure: RecipeSearchFailure? = null,
)

class RevealViewModel(
    private val recipes: RecipeRepository,
    private val preferences: PreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RevealUiState())
    val state: StateFlow<RevealUiState> = _state.asStateFlow()

    init {
        loadPair()
    }

    fun loadPair() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, failure = null) }

            val current = preferences.preferences.first()
            val request = RecipeRequest(
                craving = DefaultCraving,
                dietaryPreferences = current.dietaryPreferences,
                maxCalories = current.maxCalories,
                maxMinutes = current.maxMinutes,
                householdSize = current.householdSize,
            )

            when (val result = recipes.twoVariants(request)) {
                is RecipeSearchResult.Two -> _state.update {
                    it.copy(pair = result.variants, isLoading = false, failure = null)
                }

                is RecipeSearchResult.Failed -> _state.update {
                    it.copy(isLoading = false, failure = result.reason)
                }
            }
        }
    }

    fun onStartDeciding() {
        _state.update { it.copy(stage = RevealStage.NotificationAsk) }
    }

    fun onNotificationsAnswered(granted: Boolean) {
        viewModelScope.launch {
            preferences.update {
                it.copy(
                    notificationsEnabled = granted,
                    onboardingCompleted = true,
                )
            }
            _state.update { it.copy(stage = RevealStage.Complete) }
        }
    }

    private companion object {
        const val DefaultCraving = "chicken"
    }
}
