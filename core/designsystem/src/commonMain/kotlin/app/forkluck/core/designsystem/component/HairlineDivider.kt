package app.forkluck.core.designsystem.component

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Separation comes from this hairline, never from a drop shadow. Screens can override the colour
 * when the divider sits on the cream sheet rather than the mode ground.
 */
@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = ForkluckTheme.colors.border,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = ForkluckTheme.sizes.borderWidth,
        color = color,
    )
}
