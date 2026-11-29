package app.forkluck.ui.cook

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.HairlineIconButton
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.ProgressDots
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.platform.KeepScreenOnEffect
import app.forkluck.ui.cook.components.ExitConfirmation
import app.forkluck.ui.cook.components.IngredientChecklistOverlay
import app.forkluck.ui.cook.components.TimerPill
import org.koin.compose.viewmodel.koinViewModel

/**
 * Cook mode: one step per screen, oversized instruction, optional countdown, and an ingredients
 * checklist overlay. No navigation chrome beyond the single hairline chevron; back is confirmed.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CookScreen(
    variantId: String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CookViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(variantId) {
        viewModel.load(variantId)
    }
    KeepScreenOnEffect(enabled = true)

    BackHandler {
        when {
            state.showExitConfirmation -> viewModel.onCancelExit()
            state.isChecklistOpen -> viewModel.onCloseChecklist()
            else -> viewModel.onExitRequested()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ForkluckTheme.colors.surface),
    ) {
        val variant = state.variant
        when {
            variant != null -> CookStep(
                state = state,
                onExit = viewModel::onExitRequested,
                onPrevious = viewModel::onPrevious,
                onNext = {
                    if (state.isLastStep) {
                        onExit()
                    } else {
                        viewModel.onNext()
                    }
                },
                onToggleTimer = viewModel::onToggleTimer,
                onOpenChecklist = viewModel::onToggleChecklist,
            )

            state.isLoading -> CookLoading(onExit = onExit)

            else -> CookError(onRetry = viewModel::onRetry, onExit = onExit)
        }

        if (state.isChecklistOpen && variant != null) {
            IngredientChecklistOverlay(
                ingredients = variant.ingredients,
                checked = state.checkedIngredients,
                onToggle = viewModel::onToggleIngredient,
                onClose = viewModel::onCloseChecklist,
            )
        }

        if (state.showExitConfirmation) {
            ExitConfirmation(
                onKeepCooking = viewModel::onCancelExit,
                onExit = {
                    viewModel.onCancelExit()
                    onExit()
                },
            )
        }
    }
}

@Composable
private fun CookStep(
    state: CookUiState,
    onExit: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenChecklist: () -> Unit,
) {
    val step = state.step ?: return
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing
    val fontScale = LocalDensity.current.fontScale
    val instructionMaxLines = if (fontScale > 1.15f) Int.MAX_VALUE else 3

    ScreenScaffold(scrollable = false) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HairlineIconButton(
                onClick = onExit,
                contentDescription = "Exit cook mode",
            ) {
                Text(
                    text = "‹",
                    style = ForkluckTheme.typography.title,
                    color = colors.textPrimary,
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onOpenChecklist,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textMuted),
            ) {
                Text(
                    text = "Ingredients",
                    style = ForkluckTheme.typography.button,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(spacing.x6))
            ProgressDots(current = state.stepIndex, total = state.stepCount)
            Spacer(Modifier.height(spacing.x3))
            Text(
                text = "Step ${state.stepIndex + 1} of ${state.stepCount}",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )

            Spacer(Modifier.height(spacing.x6))
            Text(
                text = step.instruction,
                style = ForkluckTheme.typography.step,
                color = colors.textPrimary,
                maxLines = instructionMaxLines,
                overflow = TextOverflow.Ellipsis,
            )

            state.timer?.let { timer ->
                TimerPill(
                    timer = timer,
                    onToggle = onToggleTimer,
                    modifier = Modifier.padding(top = spacing.x6),
                )
            }

            Spacer(Modifier.height(spacing.x6))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.x3)) {
            SecondaryButton(
                text = "Previous",
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                enabled = !state.isFirstStep,
            )
            PrimaryButton(
                text = if (state.isLastStep) "Finish" else "Next",
                onClick = onNext,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CookLoading(onExit: () -> Unit) {
    val colors = ForkluckTheme.colors

    ScreenScaffold(scrollable = false) {
        HairlineIconButton(
            onClick = onExit,
            contentDescription = "Exit cook mode",
        ) {
            Text(
                text = "‹",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = "Preparing your steps…",
            style = ForkluckTheme.typography.body,
            color = colors.textMuted,
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun CookError(
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    ScreenScaffold(scrollable = false) {
        HairlineIconButton(
            onClick = onExit,
            contentDescription = "Exit cook mode",
        ) {
            Text(
                text = "‹",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = "We couldn't load the steps for this recipe.",
            style = ForkluckTheme.typography.body,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.x4))
        SecondaryButton(
            text = "Try again",
            onClick = onRetry,
        )
        Spacer(Modifier.weight(1f))
    }
}
