package app.forkluck.core.designsystem.token

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The only four radii in the product. Screen containers scale to 28dp, cards to 20dp, nested
 * elements to 12dp, and chips/buttons are pills. Anything else is a DESIGN.md violation.
 */
@Immutable
data class ForkluckShapes(
    val screen: Dp = 28.dp,
    val card: Dp = 20.dp,
    val inner: Dp = 12.dp,
    val pill: Dp = 999.dp,
) {
    val screenShape: RoundedCornerShape get() = RoundedCornerShape(screen)
    val cardShape: RoundedCornerShape get() = RoundedCornerShape(card)
    val innerShape: RoundedCornerShape get() = RoundedCornerShape(inner)
    val pillShape: RoundedCornerShape get() = RoundedCornerShape(pill)

    companion object {
        val Default = ForkluckShapes()
    }
}
