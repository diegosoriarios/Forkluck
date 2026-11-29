package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Optional single-choice row used by the household-size frame. Same ground rules as the chips:
 * 0.5px hairline, nested radius, ink fill when selected.
 */
@Composable
fun SegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val controlShape = RoundedCornerShape(shapes.inner)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(controlShape)
            .border(sizes.borderWidth, colors.border, controlShape),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = sizes.controlHeight)
                    .background(if (selected) colors.chipSelectedBackground else Color.Transparent)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) },
                    )
                    .semantics(mergeDescendants = true) { }
                    .padding(horizontal = spacing.x2),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = ForkluckTheme.typography.card,
                    color = when {
                        !enabled -> colors.actionDisabledContent
                        selected -> colors.chipSelectedForeground
                        else -> colors.textSecondary
                    },
                )
            }
        }
    }
}
