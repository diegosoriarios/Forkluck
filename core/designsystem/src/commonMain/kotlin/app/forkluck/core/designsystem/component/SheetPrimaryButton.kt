package app.forkluck.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.designsystem.token.ForkluckPalette

/**
 * Primary action that sits on the cream sheet. The sheet is light in every mode, so the mode's
 * cream-on-forest button would disappear; this variant inks the pill instead.
 */
@Composable
fun SheetPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = sizes.controlHeight),
        enabled = enabled,
        shape = ForkluckTheme.shapes.pillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.sheetActionBackground,
            contentColor = colors.sheetActionForeground,
            disabledContainerColor = colors.sheetActionBackground.copy(
                alpha = ForkluckPalette.DisabledContainerAlpha,
            ),
            disabledContentColor = colors.sheetActionBackground.copy(
                alpha = ForkluckPalette.DisabledAlpha,
            ),
        ),
        contentPadding = PaddingValues(horizontal = spacing.x6, vertical = spacing.x3),
    ) {
        Text(
            text = text,
            style = ForkluckTheme.typography.button,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
