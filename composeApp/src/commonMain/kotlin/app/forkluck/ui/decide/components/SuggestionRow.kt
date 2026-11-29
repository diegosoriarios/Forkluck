package app.forkluck.ui.decide.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.ui.decide.DecideSuggestion

/**
 * Compact suggestion row shown before the first search: one tap loads the pre-computed pair without
 * a network round trip.
 */
@Composable
fun SuggestionRow(
    suggestion: DecideSuggestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.innerShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, shapes.innerShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = spacing.x4, vertical = spacing.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = suggestion.title,
                style = ForkluckTheme.typography.card,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(spacing.x1))
            Text(
                text = suggestion.detail,
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
        }
        Text(
            text = "›",
            style = ForkluckTheme.typography.button,
            color = colors.textSecondary,
        )
    }
}
