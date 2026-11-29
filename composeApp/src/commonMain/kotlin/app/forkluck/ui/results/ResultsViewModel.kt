package app.forkluck.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.RecipeSearchResult
import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.TwoVariants
import app.forkluck.ui.home.HomeRequest
import app.forkluck.ui.home.HomeRequestStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ResultsPhase {
    /** Two skeleton cards at final dimensions. No spinner anywhere. */
    Loading,

    /** Exactly two variants. */
    Results,

    /** The backend answered, but not with two variants. */
    Empty,

    /** Network, server or payload failure. */
    Error,
}

data class ResultsUiState(
    val craving: String = "",
    val phase: ResultsPhase = ResultsPhase.Loading,
    val pair: TwoVariants? = null,
    val failureMessage: String? = null,
    /** Increments once per successful search; the paywall counts these. */
    val searchToken: Int = 0,
)

/**
 * Owns one answer to one craving. The only exit from a search is a [RecipeSearchResult.Two], so the
 * screen can never be asked to render one card or three.
 */
class ResultsViewModel(
    private val craving: String,
    private val requests: HomeRequestStore,
    private val recipes: RecipeRepository,
    private val preferences: PreferencesRepository,
) : ViewModel() {

    private val request: HomeRequest =
        requests.last()?.takeIf { it.craving == craving }
            ?: HomeRequest(craving = craving, pantry = emptyList())

    private val _state = MutableStateFlow(ResultsUiState(craving = craving))
    val state: StateFlow<ResultsUiState> = _state.asStateFlow()

    private var lastPairIds: Set<String> = emptySet()

    init {
        search(excludedVariantIds = emptySet())
    }

    fun onRegenerate() {
        search(excludedVariantIds = lastPairIds)
    }

    fun onTryAgain() {
        search(excludedVariantIds = emptySet())
    }

    private fun search(excludedVariantIds: Set<String>) {
        _state.update {
            it.copy(phase = ResultsPhase.Loading, failureMessage = null, pair = null)
        }

        viewModelScope.launch {
            val current = preferences.preferences.first()
            val recipeRequest = RecipeRequest(
                craving = request.craving,
                pantry = request.pantry,
                dietaryPreferences = current.dietaryPreferences,
                maxCalories = current.maxCalories,
                maxMinutes = current.maxMinutes,
                householdSize = current.householdSize,
                excludedVariantIds = excludedVariantIds,
            )

            when (val result = recipes.twoVariants(recipeRequest)) {
                is RecipeSearchResult.Two -> {
                    val ordered = TwoVariants.ordered(result.variants.first, result.variants.second)
                    lastPairIds = ordered.all.mapTo(mutableSetOf()) { it.id }
                    _state.update {
                        it.copy(
                            phase = ResultsPhase.Results,
                            pair = ordered,
                            failureMessage = null,
                            searchToken = it.searchToken + 1,
                        )
                    }
                }

                is RecipeSearchResult.Failed -> _state.update {
                    it.copy(
                        phase = if (result.reason == RecipeSearchFailure.NoVariants) {
                            ResultsPhase.Empty
                        } else {
                            ResultsPhase.Error
                        },
                        pair = null,
                        failureMessage = result.reason.toMessage(),
                    )
                }
            }
        }
    }
}

private fun RecipeSearchFailure.toMessage(): String = when (this) {
    RecipeSearchFailure.Network -> "We couldn't reach the kitchen. Check your connection."
    RecipeSearchFailure.Server -> "The kitchen is having a moment. Try again in a second."
    RecipeSearchFailure.InvalidRequest -> "Tell us what you're craving first."
    RecipeSearchFailure.NoVariants -> "Nothing matched that craving. Try another."
    RecipeSearchFailure.Malformed -> "Something came out wrong. Try again."
    RecipeSearchFailure.Unknown -> "Something came out wrong. Try again."
}
