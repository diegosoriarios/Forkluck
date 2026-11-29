package app.forkluck.ui.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class StartDestination {
    Onboarding,
    Decide,
}

sealed interface RootUiState {
    data object Loading : RootUiState
    data class Ready(val start: StartDestination) : RootUiState
}

/**
 * Decides the launch destination exactly once, from the persisted onboarding flag. It deliberately
 * does not track later changes: the graph is built once, and onboarding completion is a navigation
 * event inside that graph, not a graph rebuild.
 */
class RootViewModel(
    preferences: PreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<RootUiState>(RootUiState.Loading)
    val state: StateFlow<RootUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val current = preferences.preferences.first()
            _state.value = RootUiState.Ready(
                start = if (current.onboardingCompleted) {
                    StartDestination.Decide
                } else {
                    StartDestination.Onboarding
                },
            )
        }
    }
}
