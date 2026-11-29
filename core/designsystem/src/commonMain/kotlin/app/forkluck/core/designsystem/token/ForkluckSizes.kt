package app.forkluck.core.designsystem.token

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Component sizing. Cook mode uses oversized controls per DESIGN.md; every mode keeps a 48dp
 * minimum touch target.
 */
@Immutable
data class ForkluckSizes(
    val mode: ForkluckMode,
    val minTouchTarget: Dp = 48.dp,
    val chipHeight: Dp = 32.dp,
    val progressDotSize: Dp = 6.dp,
    val skeletonBarHeight: Dp = 10.dp,
    val iconButtonSize: Dp = 40.dp,
    val sheetShadowElevation: Dp = 8.dp,
    val timerRingSize: Dp = 44.dp,
    val timerRingStroke: Dp = 0.5.dp,
    val borderWidth: Dp = 0.5.dp,
    val imageWellAspectRatio: Float = 16f / 10f,
) {
    val controlHeight: Dp = if (mode == ForkluckMode.Cook) 64.dp else 52.dp

    companion object {
        fun of(mode: ForkluckMode): ForkluckSizes = ForkluckSizes(mode = mode)
    }
}
