package app.forkluck.ui.detail

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.HairlineIconButton
import app.forkluck.core.designsystem.component.ImageWell
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.RecipeVariant
import app.forkluck.ui.detail.components.DetailSheet
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DetailScreen(
    variantId: String,
    onStartCooking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(variantId) {
        viewModel.load(variantId)
    }

    val variant = state.variant
    when {
        variant != null -> DetailContent(
            variant = variant,
            sheetExpanded = state.isSheetExpanded,
            onToggleSheet = viewModel::onToggleSheet,
            onStartCooking = onStartCooking,
            onBack = onBack,
            modifier = modifier,
        )

        state.isLoading -> DetailLoading(onBack = onBack, modifier = modifier)

        else -> DetailError(onBack = onBack, onRetry = viewModel::onRetry, modifier = modifier)
    }
}

@Composable
private fun DetailContent(
    variant: RecipeVariant,
    sheetExpanded: Boolean,
    onToggleSheet: () -> Unit,
    onStartCooking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val motion = ForkluckTheme.motion

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        val heroHeight = maxHeight * 0.40f
        val collapsedHeight = maxHeight * 0.40f
        val expandedHeight = maxHeight * 0.86f
        val sheetHeight by animateDpAsState(
            targetValue = if (sheetExpanded) expandedHeight else collapsedHeight,
            animationSpec = tween(
                durationMillis = motion.durationModeMillis,
                easing = motion.easeOut,
            ),
            label = "detail-sheet",
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight),
            ) {
                ImageWell(
                    caption = variant.recipe.imageCaption,
                    modifier = Modifier.fillMaxSize(),
                    aspectRatio = null,
                    shape = RectangleShape,
                )
                HairlineIconButton(
                    onClick = onBack,
                    contentDescription = "Back",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(spacing.x4),
                ) {
                    Text(
                        text = "‹",
                        style = ForkluckTheme.typography.title,
                        color = colors.textPrimary,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.gutter, vertical = spacing.x4),
            ) {
                Text(
                    text = variant.recipe.name,
                    style = ForkluckTheme.typography.title,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.x2))
                Text(
                    text = "${variant.calories} kcal · ${variant.totalMinutes} min · " +
                        "${variant.recipe.servings} servings",
                    style = ForkluckTheme.typography.num,
                    color = colors.textSecondary,
                )
            }
        }

        val sheetShape = RoundedCornerShape(topStart = shapes.screen, topEnd = shapes.screen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight)
                .shadow(elevation = sizes.sheetShadowElevation, shape = sheetShape)
                .clip(sheetShape)
                .background(colors.surfaceSheet),
        ) {
            DetailSheet(
                variant = variant,
                expanded = sheetExpanded,
                onToggle = onToggleSheet,
                onStartCooking = onStartCooking,
            )
        }
    }
}

@Composable
private fun DetailLoading(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        ImageWell(
            caption = "Recipe photo",
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight * 0.40f),
            aspectRatio = null,
            shape = RectangleShape,
        )

        HairlineIconButton(
            onClick = onBack,
            contentDescription = "Back",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(spacing.x4),
        ) {
            Text(
                text = "‹",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
        }

        val sheetShape = RoundedCornerShape(topStart = shapes.screen, topEnd = shapes.screen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(maxHeight * 0.40f)
                .clip(sheetShape)
                .background(colors.surfaceSheet)
                .padding(spacing.x6),
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (index == 0) 0.5f else 0.85f)
                        .height(sizes.skeletonBarHeight)
                        .clip(RoundedCornerShape(shapes.pill))
                        .background(colors.sheetBorder),
                )
                Spacer(Modifier.height(spacing.x3))
            }
        }
    }
}

@Composable
private fun DetailError(
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
    ) {
        HairlineIconButton(
            onClick = onBack,
            contentDescription = "Back",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(spacing.x4),
        ) {
            Text(
                text = "‹",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = spacing.gutter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "We couldn't load this recipe.",
                style = ForkluckTheme.typography.body,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(spacing.x4))
            SecondaryButton(
                text = "Try again",
                onClick = onRetry,
            )
        }
    }
}
