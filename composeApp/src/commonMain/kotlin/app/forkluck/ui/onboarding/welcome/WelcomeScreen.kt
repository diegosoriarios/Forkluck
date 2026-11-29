package app.forkluck.ui.onboarding.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import app.forkluck.core.designsystem.component.WelcomeHero
import app.forkluck.ui.onboarding.OnboardingFrame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.compose.viewmodel.koinViewModel

data class WelcomeUiState(
    val headline: String = "Dinner, decided.",
    val promise: String = "Two options, always. One lighter, one faster.",
    val ctaLabel: String = "Show me",
)

/**
 * Frame 1 has no inputs; the view model still owns the copy so the screen renders state and
 * nothing else.
 */
class WelcomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(WelcomeUiState())
    val state: StateFlow<WelcomeUiState> = _state.asStateFlow()
}

@Composable
fun WelcomeScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    OnboardingFrame(
        title = state.headline,
        supporting = state.promise,
        primaryLabel = state.ctaLabel,
        onPrimary = onContinue,
        step = 0,
        modifier = modifier,
        hero = { WelcomeHero() },
        animateTitleIn = true,
    )
}
