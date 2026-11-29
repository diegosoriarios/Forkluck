package app.forkluck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Skeleton of one recipe card at the card's final dimensions. The loading state is two of these,
 * never a spinner.
 */
@Composable
fun RecipeCardSkeleton(modifier: Modifier = Modifier) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val barShape = RoundedCornerShape(shapes.pill)

    Column(
        modifier = modifier
            .clip(shapes.cardShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, shapes.cardShape)
            .padding(spacing.x3),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(sizes.imageWellAspectRatio)
                .clip(RoundedCornerShape(shapes.inner))
                .background(colors.imageWellFill),
        )

        Spacer(Modifier.height(spacing.x3))
        SkeletonBar(fraction = 0.35f, color = colors.border, shape = barShape, height = sizes.skeletonBarHeight)
        Spacer(Modifier.height(spacing.x2))
        SkeletonBar(fraction = 0.85f, color = colors.border, shape = barShape, height = sizes.skeletonBarHeight)
        Spacer(Modifier.height(spacing.x2))
        SkeletonBar(fraction = 0.55f, color = colors.border, shape = barShape, height = sizes.skeletonBarHeight)
        Spacer(Modifier.height(spacing.x3))
        HairlineDivider()
        Spacer(Modifier.height(spacing.x2))
        SkeletonBar(fraction = 0.75f, color = colors.border, shape = barShape, height = sizes.skeletonBarHeight)
    }
}

@Composable
private fun SkeletonBar(
    fraction: Float,
    color: Color,
    shape: RoundedCornerShape,
    height: Dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(height)
            .clip(shape)
            .background(color),
    )
}
