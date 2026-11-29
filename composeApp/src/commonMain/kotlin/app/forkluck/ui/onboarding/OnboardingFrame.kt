package app.forkluck.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.ProgressDots
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import kotlinx.coroutines.delay

/**
 * Shared frame for onboarding: optional progress dots, serif headline, supporting line, the frame's
 * own content, and one primary action pinned at the bottom. The middle scrolls so large dynamic
 * type never pushes the action off-screen.
 */
@Composable
fun OnboardingFrame(
    title: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    step: Int? = null,
    supporting: String? = null,
    primaryEnabled: Boolean = true,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    hero: (@Composable () -> Unit)? = null,
    animateTitleIn: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val spacing = ForkluckTheme.spacing
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes
    val motion = ForkluckTheme.motion

    val titleProgress = remember { Animatable(if (animateTitleIn) 0f else 1f) }
    LaunchedEffect(animateTitleIn) {
        if (animateTitleIn) {
            delay(motion.heroTitleDelayMillis.toLong())
            titleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(motion.durationModeMillis, easing = motion.easeOut),
            )
        } else {
            titleProgress.snapTo(1f)
        }
    }

    ScreenScaffold(modifier = modifier, scrollable = false) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            if (step != null) {
                ProgressDots(current = step)
                Spacer(Modifier.height(spacing.x6))
            }

            if (hero != null) {
                hero()
                Spacer(Modifier.height(spacing.x6))
            }

            Text(
                text = title,
                modifier = Modifier.graphicsLayer {
                    alpha = titleProgress.value
                    translationY = (1f - titleProgress.value) * 12.dp.toPx()
                },
                style = ForkluckTheme.typography.display,
                color = colors.textPrimary,
            )

            if (animateTitleIn) {
                Spacer(Modifier.height(spacing.x3))
                Box(
                    modifier = Modifier
                        .height(sizes.borderWidth)
                        .width(64.dp * titleProgress.value)
                        .background(colors.border),
                )
            }

            if (supporting != null) {
                Spacer(Modifier.height(spacing.x3))
                Text(
                    text = supporting,
                    style = ForkluckTheme.typography.body,
                    color = colors.textSecondary,
                )
            }

            Spacer(Modifier.height(spacing.x8))
            content()
            Spacer(Modifier.height(spacing.x8))
        }

        PrimaryButton(
            text = primaryLabel,
            onClick = onPrimary,
            modifier = Modifier.fillMaxWidth(),
            enabled = primaryEnabled,
        )

        if (secondaryLabel != null && onSecondary != null) {
            Spacer(Modifier.height(spacing.x2))
            SecondaryButton(
                text = secondaryLabel,
                onClick = onSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
