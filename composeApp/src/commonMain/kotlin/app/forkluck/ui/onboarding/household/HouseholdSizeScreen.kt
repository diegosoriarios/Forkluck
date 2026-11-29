package app.forkluck.ui.onboarding.household

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.designsystem.component.SegmentedControl
import app.forkluck.core.model.UserPreferences
import app.forkluck.ui.onboarding.OnboardingFrame
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

data class HouseholdSizeUiState(
    val selected: Int = UserPreferences.DefaultHouseholdSize,
    val sizes: List<Int> = UserPreferences.HouseholdRange.toList(),
)

class HouseholdSizeViewModel(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<HouseholdSizeUiState> = preferences.preferences
        .map { HouseholdSizeUiState(selected = it.householdSize) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HouseholdSizeUiState(),
        )

    fun onSelect(size: Int) {
        viewModelScope.launch {
            preferences.update {
                it.copy(householdSize = size.coerceIn(UserPreferences.HouseholdRange))
            }
        }
    }
}

@Composable
fun HouseholdSizeScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HouseholdSizeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    OnboardingFrame(
        title = "Who's eating?",
        supporting = "We'll scale the portions.",
        primaryLabel = "Continue",
        onPrimary = onContinue,
        step = 4,
        modifier = modifier,
    ) {
        SegmentedControl(
            labels = state.sizes.map { it.toString() },
            selectedIndex = state.sizes.indexOf(state.selected).coerceAtLeast(0),
            onSelect = { index -> viewModel.onSelect(state.sizes[index]) },
        )
    }
}
