package app.forkluck.ui.subscription.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.forkluck.core.subscriptions.PaywallOffering
import app.forkluck.ui.subscription.PaywallKind

/**
 * Bottom-sheet paywall over the results. The cards stay visible and dimmed behind the scrim; the
 * sheet is dismissible, scrolls under large type, and never blocks the first pair of a search.
 */
@Composable
fun PaywallSheet(
    kind: PaywallKind,
    offering: PaywallOffering?,
    isPurchasing: Boolean,
    message: String?,
    onPurchase: () -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val spacing = ForkluckTheme.spacing

    val title = when (kind) {
        PaywallKind.Soft -> "Two is the whole app."
        PaywallKind.Hard -> "You've used today's three."
    }
    val body = when (kind) {
        PaywallKind.Soft ->
            "You've seen the loop. Pro keeps \"Show me two more\" unlimited, so you can keep " +
                "flipping between lighter and faster."
        PaywallKind.Hard ->
            "Free includes three re-queries a day. Pro makes them unlimited; the first pair for " +
                "any craving stays free."
    }
    val priceLine = offering
        ?.let { "${it.priceLabel} ${it.periodLabel}".trim() }
        ?: "Store pricing unavailable"

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        ModalScrim(onDismiss = onDismiss)

        val sheetShape = RoundedCornerShape(topStart = shapes.screen, topEnd = shapes.screen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = maxHeight * 0.86f)
                .clip(sheetShape)
                .background(colors.surfaceCard)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = "Forkluck Pro" },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.gutter)
                    .padding(top = spacing.x3, bottom = spacing.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FORKLUCK PRO",
                    style = ForkluckTheme.typography.section,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary),
                ) {
                    Text(
                        text = "Not now",
                        style = ForkluckTheme.typography.button,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.gutter)
                    .padding(bottom = spacing.x6),
            ) {
                Text(
                    text = title,
                    style = ForkluckTheme.typography.title,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.x2))
                Text(
                    text = body,
                    style = ForkluckTheme.typography.body,
                    color = colors.textSecondary,
                )

                Spacer(Modifier.height(spacing.x4))
                Text(
                    text = priceLine,
                    style = ForkluckTheme.typography.value,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.x1))
                Text(
                    text = "Cancel anytime.",
                    style = ForkluckTheme.typography.meta,
                    color = colors.textSecondary,
                )

                if (message != null) {
                    Spacer(Modifier.height(spacing.x3))
                    Text(
                        text = message,
                        style = ForkluckTheme.typography.meta,
                        color = colors.textSecondary,
                    )
                }

                Spacer(Modifier.height(spacing.x4))
                PrimaryButton(
                    text = if (isPurchasing) "Opening the store…" else "Go Pro",
                    onClick = onPurchase,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = offering != null && !isPurchasing,
                )
                Spacer(Modifier.height(spacing.x2))
                SecondaryButton(
                    text = "Restore purchases",
                    onClick = onRestore,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(spacing.x3))
                Text(
                    text = "Your first pair for any craving is always free.",
                    style = ForkluckTheme.typography.meta,
                    color = colors.textMuted,
                )
            }
        }
    }
}
