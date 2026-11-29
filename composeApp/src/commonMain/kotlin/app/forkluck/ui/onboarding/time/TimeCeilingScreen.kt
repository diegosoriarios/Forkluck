package app.forkluck.ui.onboarding.time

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

private const val StepMinutes = 5

data class TimeCeilingUiState(
    val value: Int = UserPreferences.DefaultTimeCeiling,
    val range: IntRange = UserPreferences.MinuteRange,
)

class TimeCeilingViewModel(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<TimeCeilingUiState> = preferences.preferences
        .map { TimeCeilingUiState(value = it.maxMinutes) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TimeCeilingUiState(),
        )

    fun onValueChange(raw: Int) {
        val stepped = (raw / StepMinutes.toFloat()).roundToInt() * StepMinutes
        viewModelScope.launch {
            preferences.update {
                it.copy(maxMinutes = stepped.coerceIn(UserPreferences.MinuteRange))
            }
        }
    }
}

@Composable
fun TimeCeilingScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TimeCeilingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = ForkluckTheme.colors

    OnboardingFrame(
        title = "Time you've got",
        supporting = "Dinner has to fit.",
        primaryLabel = "Continue",
        onPrimary = onContinue,
        step = 2,
        modifier = modifier,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.value.toString(),
                style = ForkluckTheme.typography.value,
                color = colors.textPrimary,
            )
            Text(
                text = " min",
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
