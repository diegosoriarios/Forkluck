package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.designsystem.token.ForkluckPalette

/**
 * The one place the iridescent gradient is allowed: a 4px gradient rim around an ink capsule.
 *
 * The original design put cream text directly on the gradient, which fails 4.5:1 on the ochre and
 * pale stops. Keeping the gradient as the rim preserves the single gradient element while the label
 * sits on ink, where contrast is 12.7:1.
 */
@Composable
fun RegenerationButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Box(
        modifier = modifier
            .heightIn(min = sizes.controlHeight)
            .clip(shapes.pillShape)
            .background(Brush.horizontalGradient(ForkluckPalette.AccentGradient))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { }
            .padding(spacing.x1),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shapes.pillShape)
                .background(ForkluckPalette.TextPrimary)
                .padding(horizontal = spacing.x6, vertical = spacing.x3),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = ForkluckTheme.typography.button,
                color = if (enabled) {
                    ForkluckPalette.TextOnDark
                } else {
                    ForkluckPalette.TextOnDark.copy(alpha = 0.6f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
