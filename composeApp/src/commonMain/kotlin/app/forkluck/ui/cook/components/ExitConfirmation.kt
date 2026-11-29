package app.forkluck.ui.cook.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.component.ModalScrim
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Confirmation shown when the chevron or the system back gesture asks to leave cook mode. Leaving
 * intentionally (Finish) does not pass through here.
 */
@Composable
fun ExitConfirmation(
    onKeepCooking: () -> Unit,
    onExit: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Box(modifier = Modifier.fillMaxSize()) {
        ModalScrim(onDismiss = onKeepCooking)

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = spacing.gutter)
                .clip(shapes.cardShape)
                .background(colors.surfaceRaised)
                .border(sizes.borderWidth, colors.border, shapes.cardShape)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = "Leave cook mode" }
                .padding(spacing.x6),
        ) {
            Text(
                text = "Leave cook mode?",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = "Your place in the steps won't be kept.",
                style = ForkluckTheme.typography.body,
                color = colors.textMuted,
            )
            Spacer(Modifier.height(spacing.x6))
            PrimaryButton(
                text = "Keep cooking",
                onClick = onKeepCooking,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(spacing.x2))
            SecondaryButton(
                text = "Exit",
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
