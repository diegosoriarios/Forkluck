package app.forkluck.core.designsystem.token

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic colour mapping for one mode. Components read these, never raw palette values, so a
 * component written for Decide keeps its meaning when the same component is used in Detail or Cook.
 */
@Immutable
data class ForkluckColors(
    val mode: ForkluckMode,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceCard: Color,
    val surfaceSheet: Color,
    val imageWellFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val actionPrimaryBackground: Color,
    val actionPrimaryForeground: Color,
    val actionSecondaryForeground: Color,
    val actionDisabledContent: Color,
    val chipBackground: Color,
    val chipSelectedBackground: Color,
    val chipSelectedForeground: Color,
    val metricBackground: Color,
    val metricForeground: Color,
    val metricBorder: Color,
    val sheetTextPrimary: Color,
    val sheetTextMuted: Color,
    val sheetBorder: Color,
    val sheetActionBackground: Color,
    val sheetActionForeground: Color,
    val isDark: Boolean,
) {

    companion object {

        val Decide = ForkluckColors(
            mode = ForkluckMode.Decide,
            surface = ForkluckPalette.SurfaceDecide,
            surfaceRaised = ForkluckPalette.SurfaceDecideCard,
            surfaceCard = ForkluckPalette.SurfaceDecideCard,
            surfaceSheet = ForkluckPalette.SurfaceSheet,
            imageWellFill = ForkluckPalette.BorderHairline,
            textPrimary = ForkluckPalette.TextPrimary,
            textSecondary = ForkluckPalette.TextSecondary,
            textMuted = ForkluckPalette.TextSecondary,
            border = ForkluckPalette.BorderHairline,
            actionPrimaryBackground = ForkluckPalette.TextPrimary,
            actionPrimaryForeground = ForkluckPalette.SurfaceDecide,
            actionSecondaryForeground = ForkluckPalette.TextPrimary,
            actionDisabledContent = ForkluckPalette.TextPrimary.copy(alpha = ForkluckPalette.DisabledAlpha),
            chipBackground = Color.Transparent,
            chipSelectedBackground = ForkluckPalette.TextPrimary,
            chipSelectedForeground = ForkluckPalette.SurfaceDecide,
            metricBackground = ForkluckPalette.SurfaceDecideCard,
            metricForeground = ForkluckPalette.TextPrimary,
            metricBorder = ForkluckPalette.BorderHairline,
            sheetTextPrimary = ForkluckPalette.TextPrimary,
            sheetTextMuted = ForkluckPalette.TextOnSheetMuted,
            sheetBorder = ForkluckPalette.BorderHairline,
            sheetActionBackground = ForkluckPalette.TextPrimary,
            sheetActionForeground = ForkluckPalette.SurfaceSheet,
            isDark = false,
        )

        val Detail = ForkluckColors(
            mode = ForkluckMode.Detail,
            surface = ForkluckPalette.SurfaceDetail,
            surfaceRaised = ForkluckPalette.SurfaceDetailRaised,
            surfaceCard = ForkluckPalette.SurfaceDetailRaised,
            surfaceSheet = ForkluckPalette.SurfaceSheet,
            imageWellFill = ForkluckPalette.SurfaceDetailRaised,
            textPrimary = ForkluckPalette.TextOnDark,
            textSecondary = ForkluckPalette.TextOnDarkMuted,
            textMuted = ForkluckPalette.TextOnDarkMuted,
            border = ForkluckPalette.BorderOnDark,
            actionPrimaryBackground = ForkluckPalette.SurfaceSheet,
            actionPrimaryForeground = ForkluckPalette.SurfaceDetail,
            actionSecondaryForeground = ForkluckPalette.TextOnDark,
            actionDisabledContent = ForkluckPalette.TextOnDark.copy(alpha = ForkluckPalette.DisabledAlpha),
            chipBackground = Color.Transparent,
            chipSelectedBackground = ForkluckPalette.SurfaceSheet,
            chipSelectedForeground = ForkluckPalette.SurfaceDetail,
            metricBackground = ForkluckPalette.SurfaceDetailRaised,
            metricForeground = ForkluckPalette.TextOnDark,
            metricBorder = ForkluckPalette.BorderOnDark,
            sheetTextPrimary = ForkluckPalette.TextPrimary,
            sheetTextMuted = ForkluckPalette.TextOnSheetMuted,
            sheetBorder = ForkluckPalette.BorderHairline,
            sheetActionBackground = ForkluckPalette.TextPrimary,
            sheetActionForeground = ForkluckPalette.SurfaceSheet,
            isDark = true,
        )

        val Cook = ForkluckColors(
            mode = ForkluckMode.Cook,
            surface = ForkluckPalette.SurfaceCook,
            surfaceRaised = ForkluckPalette.SurfaceCookRaised,
            surfaceCard = ForkluckPalette.SurfaceCookRaised,
            surfaceSheet = ForkluckPalette.SurfaceCookRaised,
            imageWellFill = ForkluckPalette.SurfaceCookRaised,
            textPrimary = ForkluckPalette.TextCook,
            textSecondary = ForkluckPalette.TextCookMuted,
            textMuted = ForkluckPalette.TextCookMuted,
            border = ForkluckPalette.BorderCook,
            actionPrimaryBackground = ForkluckPalette.TextCook,
            actionPrimaryForeground = ForkluckPalette.SurfaceCook,
            actionSecondaryForeground = ForkluckPalette.TextCook,
            actionDisabledContent = ForkluckPalette.TextCook.copy(alpha = ForkluckPalette.DisabledAlpha),
            chipBackground = Color.Transparent,
            chipSelectedBackground = ForkluckPalette.TextCook,
            chipSelectedForeground = ForkluckPalette.SurfaceCook,
            metricBackground = ForkluckPalette.SurfaceCookRaised,
            metricForeground = ForkluckPalette.TextCook,
            metricBorder = ForkluckPalette.BorderCook,
            sheetTextPrimary = ForkluckPalette.TextCook,
            sheetTextMuted = ForkluckPalette.TextCookMuted,
            sheetBorder = ForkluckPalette.BorderCook,
            sheetActionBackground = ForkluckPalette.TextCook,
            sheetActionForeground = ForkluckPalette.SurfaceCook,
            isDark = true,
        )

        fun of(mode: ForkluckMode): ForkluckColors = when (mode) {
            ForkluckMode.Decide -> Decide
            ForkluckMode.Detail -> Detail
            ForkluckMode.Cook -> Cook
        }
    }
}
