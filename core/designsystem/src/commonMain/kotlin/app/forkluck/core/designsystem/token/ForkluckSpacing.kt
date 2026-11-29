package app.forkluck.core.designsystem.token

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** DESIGN.md spacing scale. No composable may use a raw dp for layout spacing. */
@Immutable
data class ForkluckSpacing(
    val x1: Dp = 4.dp,
    val x2: Dp = 8.dp,
    val x3: Dp = 12.dp,
    val x4: Dp = 16.dp,
    val x5: Dp = 20.dp,
    val x6: Dp = 24.dp,
    val x8: Dp = 32.dp,
    val x10: Dp = 40.dp,
    val x14: Dp = 56.dp,
    val x18: Dp = 72.dp,
    val gutter: Dp = 20.dp,
    val cardGap: Dp = 12.dp,
) {
    companion object {
        val Default = ForkluckSpacing()
    }
}
