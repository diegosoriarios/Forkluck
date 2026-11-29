package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Optional "anything in the fridge?" chip. The visual pill is [ForkluckSizes.chipHeight] tall, but
 * the selectable target is expanded to the 48dp minimum touch target.
 */
@Composable
fun IngredientChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Box(
        modifier = modifier
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { }
            .minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(shapes.pillShape)
                .background(if (selected) colors.chipSelectedBackground else colors.chipBackground)
                .border(
                    width = sizes.borderWidth,
                    color = if (selected) Color.Transparent else colors.border,
                    shape = shapes.pillShape,
                )
                .heightIn(min = sizes.chipHeight)
                .padding(horizontal = spacing.x4, vertical = spacing.x2),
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
