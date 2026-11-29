package app.forkluck.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.designsystem.token.ForkluckPalette

@Composable
fun PrimaryButton(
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
            containerColor = colors.actionPrimaryBackground,
            contentColor = colors.actionPrimaryForeground,
            disabledContainerColor = colors.actionPrimaryBackground.copy(
                alpha = ForkluckPalette.DisabledContainerAlpha,
            ),
            disabledContentColor = colors.actionDisabledContent,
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

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = sizes.controlHeight),
        enabled = enabled,
        shape = ForkluckTheme.shapes.pillShape,
        border = BorderStroke(sizes.borderWidth, if (enabled) colors.border else colors.actionDisabledContent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.chipBackground,
            contentColor = colors.actionSecondaryForeground,
            disabledContentColor = colors.actionDisabledContent,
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
