package app.forkluck.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.forkluck.core.designsystem.resources.Res
import app.forkluck.core.designsystem.resources.welcome_hero
import app.forkluck.core.designsystem.theme.ForkluckTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private const val HeroAspectRatio = 713.52567f / 614.00006f

/**
 * The Welcome payoff: a duotone illustration in the app's one high-radius container, revealed once
 * as the card, the scene and the warm steam settle. Play-once by design; nothing loops.
 *
 * The illustration is a recolored unDraw asset (Katerina Limpitsouni, undraw.co) bundled as a
 * Compose resource; the source SVG stays in the repository for reference.
 */
@Composable
fun WelcomeHero(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val motion = ForkluckTheme.motion

    val card = remember { Animatable(if (animate) 0f else 1f) }
    val scene = remember { Animatable(if (animate) 0f else 1f) }
    val steam = remember { Animatable(if (animate) 0f else 1f) }

    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        coroutineScope {
            launch {
                card.animateTo(1f, tween(motion.durationModeMillis, easing = motion.easeOut))
            }
            launch {
                delay(motion.heroStaggerMillis.toLong())
                scene.animateTo(1f, tween(motion.durationHeroMillis, easing = motion.easeOut))
            }
            launch {
                delay((motion.durationHeroMillis / 2).toLong())
                steam.animateTo(1f, tween(motion.durationHeroMillis, easing = motion.easeOut))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = card.value
                val scale = 0.96f + 0.04f * card.value
                scaleX = scale
                scaleY = scale
            }
            .clip(shapes.screenShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, shapes.screenShape)
            .padding(spacing.x3),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(HeroAspectRatio)
                .clipToBounds(),
        ) {
            Image(
                painter = painterResource(Res.drawable.welcome_hero),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = scene.value
                        translationY = (1f - scene.value) * 24.dp.toPx()
                        val scale = 1.04f - 0.04f * scene.value
                        scaleX = scale
                        scaleY = scale
                    },
            )

            HeroSteam(
                progress = steam.value,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun HeroSteam(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val color = ForkluckTheme.colors.textMuted

    Canvas(modifier = modifier) {
        if (progress <= 0f) return@Canvas

        val strands = 3
        val baseX = size.width * 0.61f
        val baseY = size.height * 0.63f
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)

        repeat(strands) { index ->
            val local = ((progress * strands) - index).coerceIn(0f, 1f)
            if (local <= 0f) return@repeat

            val offsetX = (index - 1) * 18.dp.toPx()
            val rise = size.height * 0.26f * local
            val path = Path().apply {
                moveTo(baseX + offsetX, baseY)
                cubicTo(
                    baseX + offsetX - 12.dp.toPx(), baseY - rise * 0.35f,
                    baseX + offsetX + 14.dp.toPx(), baseY - rise * 0.7f,
                    baseX + offsetX, baseY - rise,
                )
            }

            drawPath(
                path = path,
                color = color,
                alpha = sin(local * PI).toFloat() * 0.45f,
                style = stroke,
            )
        }
    }
}
