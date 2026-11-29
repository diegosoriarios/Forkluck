package app.forkluck.ui.onboarding.diet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.designsystem.component.IngredientChip
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.DietaryPreference
import app.forkluck.ui.onboarding.OnboardingFrame
import app.forkluck.ui.common.label
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

data class DietOption(
    val preference: DietaryPreference,
    val label: String,
    val selected: Boolean,
)

data class DietAllergiesUiState(
    val options: List<DietOption> = emptyList(),
)

private fun dietaryOptions(selected: Set<DietaryPreference>): List<DietOption> =
    DietaryPreference.entries.map { preference ->
        DietOption(
            preference = preference,
            label = preference.label(),
            selected = preference in selected,
        )
    }

class DietAllergiesViewModel(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<DietAllergiesUiState> = preferences.preferences
        .map { DietAllergiesUiState(options = dietaryOptions(it.dietaryPreferences)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DietAllergiesUiState(options = dietaryOptions(emptySet())),
        )

    fun onToggle(preference: DietaryPreference) {
        viewModelScope.launch {
            preferences.update { current ->
                val next = if (preference in current.dietaryPreferences) {
                    current.dietaryPreferences - preference
                } else {
                    current.dietaryPreferences + preference
                }
                current.copy(dietaryPreferences = next)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietAllergiesScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DietAllergiesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = ForkluckTheme.spacing

    OnboardingFrame(
        title = "Anything you avoid?",
        supporting = "Pick as many as you like, or none.",
        primaryLabel = "Continue",
        onPrimary = onContinue,
        step = 3,
        modifier = modifier,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.x2),
            verticalArrangement = Arrangement.spacedBy(spacing.x2),
        ) {
            state.options.forEach { option ->
                IngredientChip(
                    label = option.label,
                    selected = option.selected,
                    onClick = { viewModel.onToggle(option.preference) },
                )
            }
        }
    }
}
