package app.forkluck.ui.onboarding.reveal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.ImageWell
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.notifications.rememberNotificationPermissionController
import app.forkluck.ui.components.RecipeVariantCard
import app.forkluck.ui.onboarding.OnboardingFrame
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RevealScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RevealViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permissionController = rememberNotificationPermissionController()
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.stage) {
        if (state.stage == RevealStage.Complete) {
            onFinished()
        }
    }

    when (state.stage) {
        RevealStage.Pair -> OnboardingFrame(
            title = "Here's tonight",
            supporting = "One lighter, one faster. Pick a side.",
            primaryLabel = "Start deciding",
            primaryEnabled = state.pair != null,
            onPrimary = viewModel::onStartDeciding,
            modifier = modifier,
        ) {
            RevealPair(state = state, onRetry = viewModel::loadPair)
        }

        RevealStage.NotificationAsk -> OnboardingFrame(
            title = "Dinner, on time",
            supporting = "We'll only nudge you at dinner time. No streaks, no noise.",
            primaryLabel = "Nudge me at dinner",
            onPrimary = {
                scope.launch {
                    viewModel.onNotificationsAnswered(permissionController.requestPermission())
                }
            },
            secondaryLabel = "Not now",
            onSecondary = { viewModel.onNotificationsAnswered(false) },
            modifier = modifier,
        )

        RevealStage.Complete -> Unit
    }
}

@Composable
private fun RevealPair(
    state: RevealUiState,
    onRetry: () -> Unit,
) {
    val spacing = ForkluckTheme.spacing
    val pair = state.pair

    when {
        pair != null -> Row(horizontalArrangement = Arrangement.spacedBy(spacing.cardGap)) {
            RecipeVariantCard(
                variant = pair.first,
                modifier = Modifier.weight(1f),
            )
            RecipeVariantCard(
                variant = pair.second,
                modifier = Modifier.weight(1f),
            )
        }

        state.failure != null -> Column {
            Text(
                text = "We couldn't plate tonight's pair.",
                style = ForkluckTheme.typography.body,
                color = ForkluckTheme.colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.x3))
            SecondaryButton(
                text = "Try again",
                onClick = onRetry,
            )
        }

        else -> Row(horizontalArrangement = Arrangement.spacedBy(spacing.cardGap)) {
            ImageWell(
                caption = "Recipe photo",
                modifier = Modifier.weight(1f),
            )
            ImageWell(
                caption = "Recipe photo",
                modifier = Modifier.weight(1f),
            )
        }
    }
}
