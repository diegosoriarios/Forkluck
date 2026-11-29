package app.forkluck.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.model.RecipeVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val variant: RecipeVariant? = null,
    val isLoading: Boolean = true,
    val failed: Boolean = false,
    val isSheetExpanded: Boolean = false,
)

/**
 * Loads the variant named by the route and owns the sheet's two frames. The Decide destination
 * stays on the back stack, so backing out returns to the pair exactly as it was left.
 */
class DetailViewModel(
    private val recipes: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private var requestedId: String? = null

    fun load(variantId: String) {
        if (requestedId == variantId) return
        requestedId = variantId
        _state.value = DetailUiState(isLoading = true)

        viewModelScope.launch {
            val variant = recipes.variant(variantId)
            _state.value = if (variant == null) {
                DetailUiState(isLoading = false, failed = true)
            } else {
                DetailUiState(variant = variant, isLoading = false)
            }
        }
    }

    fun onRetry() {
        val id = requestedId ?: return
        requestedId = null
        load(id)
    }

    fun onToggleSheet() {
        _state.update { it.copy(isSheetExpanded = !it.isSheetExpanded) }
    }
}
