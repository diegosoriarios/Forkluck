package app.forkluck.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val query: String = "",
    val pantry: List<String> = emptyList(),
    val pantryDraft: String = "",
    val isPantryEditorOpen: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean get() = query.isNotBlank()
}

/**
 * The post-onboarding landing. It owns only the question and the fridge field; the pair itself is
 * produced by Results, so Home stays a single, quiet prompt.
 */
class HomeViewModel(
    private val requests: HomeRequestStore,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value, errorMessage = null) }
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

    /**
     * Validates the question and records the request for Results. Returns the craving to navigate
     * with, or null when the field is blank.
     */
    fun submit(): String? {
        val current = _state.value
        val craving = current.query.trim()
        if (craving.isEmpty()) {
            _state.update { it.copy(errorMessage = "Tell us what you're craving first.") }
            return null
        }

        requests.put(HomeRequest(craving = craving, pantry = current.pantry))
        return craving
    }
}
