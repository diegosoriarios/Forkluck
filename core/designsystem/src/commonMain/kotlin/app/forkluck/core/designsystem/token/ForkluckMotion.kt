package app.forkluck.core.designsystem.token

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable

/**
 * DESIGN.md motion: short and restrained. Mode changes run at 220ms, presses at 160ms, both on the
 * same ease-out curve. No bounce, no parallax.
 */
@Immutable
data class ForkluckMotion(
    val durationModeMillis: Int = 220,
    val durationPressMillis: Int = 160,
    val easeOut: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
) {
    companion object {
        val Default = ForkluckMotion()
    }
}
