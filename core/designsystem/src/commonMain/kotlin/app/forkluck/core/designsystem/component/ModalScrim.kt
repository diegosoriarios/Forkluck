package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.forkluck.core.designsystem.token.ForkluckPalette

/**
 * Full-screen dismiss layer for modal sheets. It is a sibling of the sheet, carries no semantics,
 * and leaves dismissal to the sheet's own labelled action so TalkBack never lands on a nameless
 * button.
 */
@Composable
fun BoxScope.ModalScrim(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .matchParentSize()
            .background(ForkluckPalette.Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .clearAndSetSemantics { },
    )
}
