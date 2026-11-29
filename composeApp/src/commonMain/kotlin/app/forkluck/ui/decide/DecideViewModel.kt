package app.forkluck.ui.decide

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

enum class DecidePhase {
    /** Nothing searched yet: query bar plus pair suggestions. */
    Idle,

    /** Two skeleton cards at final dimensions. No spinner anywhere. */
    Loading,

    /** Exactly two variants. */
    Results,

    /** The backend answered, but not with two variants. */
    Empty,

    /** Network, server or payload failure. */
    Error,
}

data class DecideSuggestion(
    val pair: TwoVariants,
    val title: String,
    val detail: String,
)

data class DecideUiState(
    val query: String = "",
    val phase: DecidePhase = DecidePhase.Idle,
    val suggestions: List<DecideSuggestion> = emptyList(),
    val pair: TwoVariants? = null,
    val failureMessage: String? = null,
    val pantry: List<String> = emptyList(),
    val pantryDraft: String = "",
    val isPantryEditorOpen: Boolean = false,
    /** Increments once per successful explicit search; the paywall counts these. */
    val searchToken: Int = 0,
) {
    val canSubmit: Boolean get() = query.isNotBlank()
}

/**
 * Decide and Results are one screen with one state machine. The only exit from a search is a
 * [RecipeSearchResult.Two], so the screen can never be asked to render one card or three.
 */
class DecideViewModel(
    private val recipes: RecipeRepository,
    private val preferences: PreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DecideUiState())
    val state: StateFlow<DecideUiState> = _state.asStateFlow()

    private var lastPairIds: Set<String> = emptySet()

    init {
        loadSuggestions()
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
    }

    fun onSubmit() {
        if (_state.value.query.isBlank()) {
            _state.update {
                it.copy(phase = DecidePhase.Error, failureMessage = "Tell us what you're craving first.")
            }
            return
        }
        search(excludedVariantIds = emptySet())
    }

    fun onRegenerate() {
        if (_state.value.query.isBlank()) return
        search(excludedVariantIds = lastPairIds)
    }

    fun onTryAgain() {
        if (_state.value.query.isBlank()) {
            loadSuggestions()
        } else {
            search(excludedVariantIds = emptySet())
        }
    }

    fun onSelectSuggestion(index: Int) {
        val suggestion = _state.value.suggestions.getOrNull(index) ?: return
        lastPairIds = suggestion.pair.all.mapTo(mutableSetOf()) { it.id }
        _state.update {
            it.copy(
                phase = DecidePhase.Results,
                pair = suggestion.pair,
                failureMessage = null,
            )
        }
    }

    fun onOpenPantryEditor() {
        _state.update { it.copy(isPantryEditorOpen = true) }
    }

    fun onPantryDraftChange(value: String) {
        _state.update { it.copy(pantryDraft = value) }
    }

    fun onPantrySubmit() {
        _state.update { current ->
            val item = current.pantryDraft.trim()
            val duplicate = current.pantry.any { it.equals(item, ignoreCase = true) }
            if (item.isEmpty() || duplicate) {
                current.copy(pantryDraft = "", isPantryEditorOpen = false)
            } else {
                current.copy(
                    pantry = current.pantry + item,
                    pantryDraft = "",
                    isPantryEditorOpen = false,
                )
            }
        }
    }

    fun onRemovePantry(item: String) {
        _state.update { it.copy(pantry = it.pantry - item) }
    }

    private fun search(excludedVariantIds: Set<String>) {
        val snapshot = _state.value
        val query = snapshot.query.trim()
        if (query.isEmpty()) return

        _state.update { it.copy(phase = DecidePhase.Loading, failureMessage = null, pair = null) }

        viewModelScope.launch {
            val current = preferences.preferences.first()
            val request = RecipeRequest(
                craving = query,
                pantry = snapshot.pantry,
                dietaryPreferences = current.dietaryPreferences,
                maxCalories = current.maxCalories,
                maxMinutes = current.maxMinutes,
                householdSize = current.householdSize,
                excludedVariantIds = excludedVariantIds,
            )

            when (val result = recipes.twoVariants(request)) {
                is RecipeSearchResult.Two -> {
                    val ordered = TwoVariants.ordered(result.variants.first, result.variants.second)
                    lastPairIds = ordered.all.mapTo(mutableSetOf()) { it.id }
                    _state.update {
                        it.copy(
                            phase = DecidePhase.Results,
                            pair = ordered,
                            failureMessage = null,
                            searchToken = it.searchToken + 1,
                        )
                    }
                }

                is RecipeSearchResult.Failed -> _state.update {
                    it.copy(
                        phase = if (result.reason == RecipeSearchFailure.NoVariants) {
                            DecidePhase.Empty
                        } else {
                            DecidePhase.Error
                        },
                        pair = null,
                        failureMessage = result.reason.toMessage(),
                    )
                }
            }
        }
    }

    private fun loadSuggestions() {
        viewModelScope.launch {
            val suggestions = SuggestionCravings.mapNotNull { craving ->
                val result = recipes.twoVariants(RecipeRequest(craving = craving))
                val variants = (result as? RecipeSearchResult.Two)?.variants ?: return@mapNotNull null
                val ordered = TwoVariants.ordered(variants.first, variants.second)
                DecideSuggestion(
                    pair = ordered,
                    title = suggestionTitle(ordered),
                    detail = suggestionDetail(ordered),
                )
            }
            _state.update { it.copy(suggestions = suggestions) }
        }
    }

    private companion object {
        val SuggestionCravings = listOf("chicken", "pasta")

        fun suggestionTitle(pair: TwoVariants): String =
            if (pair.first.recipe.name == pair.second.recipe.name) {
                pair.first.recipe.name
            } else {
                "${pair.first.recipe.name} / ${pair.second.recipe.name}"
            }

        fun suggestionDetail(pair: TwoVariants): String {
            val lowCalories = minOf(pair.first.calories, pair.second.calories)
            val highCalories = maxOf(pair.first.calories, pair.second.calories)
            val quickMinutes = minOf(pair.first.totalMinutes, pair.second.totalMinutes)
            val slowMinutes = maxOf(pair.first.totalMinutes, pair.second.totalMinutes)
            return "$lowCalories–$highCalories kcal · $quickMinutes/$slowMinutes min"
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
