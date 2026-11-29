package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Compact figure chip used for calories, minutes and servings. The value is always rendered with
 * tabular numerals so figures line up across the two recipe cards.
 */
@Composable
fun MetricPill(
    value: String,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = modifier
            .clip(shapes.pillShape)
            .background(colors.metricBackground)
            .border(sizes.borderWidth, colors.metricBorder, shapes.pillShape)
            .padding(horizontal = spacing.x3, vertical = spacing.x1),
        horizontalArrangement = Arrangement.spacedBy(spacing.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = value,
            style = ForkluckTheme.typography.num,
            color = colors.metricForeground,
        )
        if (label != null) {
            Text(
                text = label,
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
        }
    }
}
