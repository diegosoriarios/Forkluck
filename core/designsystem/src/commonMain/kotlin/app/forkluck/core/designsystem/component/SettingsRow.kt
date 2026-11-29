package app.forkluck.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Plain settings row: label left, optional value right, hairline chevron when tappable. No card, no
 * elevation, no icon set.
 */
@Composable
fun SettingsRow(
    label: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                        .semantics(mergeDescendants = true) { }
                } else {
                    Modifier
                },
            )
            .heightIn(min = sizes.minTouchTarget)
            .padding(vertical = spacing.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = ForkluckTheme.typography.body,
            color = if (enabled) colors.textPrimary else colors.actionDisabledContent,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                text = value,
                style = ForkluckTheme.typography.meta,
                color = colors.textSecondary,
            )
        }
        if (onClick != null) {
            Spacer(Modifier.width(spacing.x2))
            Text(
                text = "›",
                style = ForkluckTheme.typography.button,
                color = colors.textSecondary,
            )
        }
    }
}
