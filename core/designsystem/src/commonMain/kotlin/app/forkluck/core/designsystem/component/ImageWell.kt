package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Forkluck ships no photography. Every image slot is this flat, labelled well.
 *
 * Defaults to a 16:10 nested well. Detail's hero passes [aspectRatio] = null and a rectangular
 * [shape] so it can be edge-to-edge and full height.
 */
@Composable
fun ImageWell(
    caption: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = ForkluckTheme.sizes.imageWellAspectRatio,
    shape: Shape = RoundedCornerShape(ForkluckTheme.shapes.inner),
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (aspectRatio != null) Modifier.aspectRatio(aspectRatio) else Modifier)
            .clip(shape)
            .background(colors.imageWellFill)
            .border(sizes.borderWidth, colors.border, shape)
            .clearAndSetSemantics { contentDescription = caption },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = caption,
            modifier = Modifier.padding(horizontal = spacing.x3),
            style = ForkluckTheme.typography.meta,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
    }
}
