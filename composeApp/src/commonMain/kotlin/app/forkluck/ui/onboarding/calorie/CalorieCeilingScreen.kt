package app.forkluck.ui.onboarding.calorie

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.UserPreferences
import app.forkluck.ui.onboarding.OnboardingFrame
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val StepKcal = 10

data class CalorieCeilingUiState(
    val value: Int = UserPreferences.DefaultCalorieCeiling,
    val range: IntRange = UserPreferences.CalorieRange,
)

class CalorieCeilingViewModel(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<CalorieCeilingUiState> = preferences.preferences
        .map { CalorieCeilingUiState(value = it.maxCalories) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalorieCeilingUiState(),
        )

    fun onValueChange(raw: Int) {
        val stepped = (raw / StepKcal.toFloat()).roundToInt() * StepKcal
        viewModelScope.launch {
            preferences.update {
                it.copy(maxCalories = stepped.coerceIn(UserPreferences.CalorieRange))
            }
        }
    }
}

@Composable
fun CalorieCeilingScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalorieCeilingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = ForkluckTheme.colors

    OnboardingFrame(
        title = "Your calorie ceiling",
        supporting = "Both options stay under this.",
        primaryLabel = "Continue",
        onPrimary = onContinue,
        step = 1,
        modifier = modifier,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.value.toString(),
                style = ForkluckTheme.typography.value,
                color = colors.textPrimary,
            )
            Text(
                text = " kcal",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
        }

        Slider(
            value = state.value.toFloat(),
            onValueChange = { viewModel.onValueChange(it.roundToInt()) },
            valueRange = state.range.first.toFloat()..state.range.last.toFloat(),
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = colors.textPrimary,
                activeTrackColor = colors.textPrimary,
                inactiveTrackColor = colors.border,
            ),
        )
    }
}
