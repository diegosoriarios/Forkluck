package app.forkluck.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Round hairline icon button: a 40px circle with a 0.5px border and a guaranteed 48dp touch target.
 *
 * The click layer is deliberately outside the 40px visual so the pointer area is 48dp; the
 * min-size layout centres the smaller circle inside it.
 */
@Composable
fun HairlineIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes

    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            }
            .minimumInteractiveComponentSize()
            .size(sizes.iconButtonSize)
            .border(sizes.borderWidth, colors.border, CircleShape),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
