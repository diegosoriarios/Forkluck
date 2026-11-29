package app.forkluck.ui.root

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.navigation.DecideRoute
import app.forkluck.navigation.ForkluckNavHost
import app.forkluck.navigation.OnboardingWelcomeRoute
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ForkluckRoot(viewModel: RootViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        RootUiState.Loading -> RootLoadingSurface()
        is RootUiState.Ready -> ForkluckNavHost(
            startDestination = when (current.start) {
                StartDestination.Onboarding -> OnboardingWelcomeRoute
                StartDestination.Decide -> DecideRoute
            },
        )
    }
}

@Composable
private fun RootLoadingSurface() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForkluckTheme.colors.surface),
    )
}
