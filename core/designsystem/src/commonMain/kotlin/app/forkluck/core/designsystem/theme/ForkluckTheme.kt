package app.forkluck.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import app.forkluck.core.designsystem.token.ForkluckColors
import app.forkluck.core.designsystem.token.ForkluckMode
import app.forkluck.core.designsystem.token.ForkluckMotion
import app.forkluck.core.designsystem.token.ForkluckShapes
import app.forkluck.core.designsystem.token.ForkluckSizes
import app.forkluck.core.designsystem.token.ForkluckSpacing
import app.forkluck.core.designsystem.token.ForkluckTypography
import app.forkluck.core.designsystem.token.forkluckSansFontFamily
import app.forkluck.core.designsystem.token.forkluckSerifFontFamily
import app.forkluck.core.designsystem.token.forkluckTypography

val LocalForkluckMode = staticCompositionLocalOf { ForkluckMode.Decide }
val LocalForkluckColors = staticCompositionLocalOf { ForkluckColors.Decide }
val LocalForkluckSpacing = staticCompositionLocalOf { ForkluckSpacing.Default }
val LocalForkluckShapes = staticCompositionLocalOf { ForkluckShapes.Default }
val LocalForkluckMotion = staticCompositionLocalOf { ForkluckMotion.Default }
val LocalForkluckSizes = staticCompositionLocalOf<ForkluckSizes> {
    error("ForkluckSizes requested outside a Forkluck theme")
}
val LocalForkluckTypography = staticCompositionLocalOf<ForkluckTypography> {
    error("ForkluckTypography requested outside a Forkluck theme")
}

/** Token accessors, mirroring the shape of `MaterialTheme`. */
object ForkluckTheme {

    val mode: ForkluckMode
        @Composable @ReadOnlyComposable get() = LocalForkluckMode.current

    val colors: ForkluckColors
        @Composable @ReadOnlyComposable get() = LocalForkluckColors.current

    val spacing: ForkluckSpacing
        @Composable @ReadOnlyComposable get() = LocalForkluckSpacing.current

    val shapes: ForkluckShapes
        @Composable @ReadOnlyComposable get() = LocalForkluckShapes.current

    val motion: ForkluckMotion
        @Composable @ReadOnlyComposable get() = LocalForkluckMotion.current

    val sizes: ForkluckSizes
        @Composable @ReadOnlyComposable get() = LocalForkluckSizes.current

    val typography: ForkluckTypography
        @Composable @ReadOnlyComposable get() = LocalForkluckTypography.current
}

/**
 * Root of the mode system. All three wrappers are thin entry points into this one implementation,
 * so the token set can never drift between modes.
 */
@Composable
fun ForkluckTheme(
    mode: ForkluckMode,
    content: @Composable () -> Unit,
) {
    val colors = ForkluckColors.of(mode)
    val sizes = remember(mode) { ForkluckSizes.of(mode) }

    val serif = remember { forkluckSerifFontFamily() }
    val sans = remember { forkluckSansFontFamily() }
    val typography = remember(serif, sans) { forkluckTypography(serif, sans) }

    CompositionLocalProvider(
        LocalForkluckMode provides mode,
        LocalForkluckColors provides colors,
        LocalForkluckSpacing provides ForkluckSpacing.Default,
        LocalForkluckShapes provides ForkluckShapes.Default,
        LocalForkluckMotion provides ForkluckMotion.Default,
        LocalForkluckSizes provides sizes,
        LocalForkluckTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = typography.toMaterialTypography(),
            shapes = Shapes(
                extraSmall = RoundedCornerShape(ForkluckShapes.Default.inner),
                small = RoundedCornerShape(ForkluckShapes.Default.inner),
                medium = RoundedCornerShape(ForkluckShapes.Default.card),
                large = RoundedCornerShape(ForkluckShapes.Default.screen),
                extraLarge = RoundedCornerShape(ForkluckShapes.Default.screen),
            ),
            content = content,
        )
    }
}

@Composable
fun ForkluckDecideTheme(content: @Composable () -> Unit) =
    ForkluckTheme(ForkluckMode.Decide, content)

@Composable
fun ForkluckDetailTheme(content: @Composable () -> Unit) =
    ForkluckTheme(ForkluckMode.Detail, content)

@Composable
fun ForkluckCookTheme(content: @Composable () -> Unit) =
    ForkluckTheme(ForkluckMode.Cook, content)

private fun ForkluckColors.toMaterialColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = actionPrimaryBackground,
        onPrimary = actionPrimaryForeground,
        secondary = actionSecondaryForeground,
        onSecondary = surface,
        background = surface,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceRaised,
        onSurfaceVariant = textSecondary,
        outline = border,
        outlineVariant = border,
    )
}

private fun ForkluckTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = display,
    displayMedium = display,
    displaySmall = title,
    headlineLarge = title,
    headlineMedium = title,
    headlineSmall = title,
    titleLarge = card,
    titleMedium = card,
    titleSmall = card,
    bodyLarge = body,
    bodyMedium = body,
    bodySmall = meta,
    labelLarge = button,
    labelMedium = section,
    labelSmall = meta,
)
