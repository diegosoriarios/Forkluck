package app.forkluck.core.designsystem.token

import androidx.compose.ui.graphics.Color

/**
 * Verbatim values from the DESIGN.md token sheet. Nothing in this package may invent a colour.
 */
object ForkluckPalette {

    // Decide
    val SurfaceDecide = Color(0xFFF6F1E7)
    val SurfaceDecideCard = Color(0xFFFFFFFF)

    // Detail
    val SurfaceDetail = Color(0xFF1E3A2F)
    val SurfaceDetailRaised = Color(0xFF2C4E3E)
    val SurfaceSheet = Color(0xFFF3EDE2)

    // Cook
    val SurfaceCook = Color(0xFF0D0D0D)
    val SurfaceCookRaised = Color(0xFF2B2B2B)

    // Text
    val TextPrimary = Color(0xFF2B2724)
    // Darkened from #8A8175 so 11–13px secondary text clears 4.5:1 on bone and the cream sheet.
    val TextSecondary = Color(0xFF736B5F)
    val TextOnDark = Color(0xFFF3EDE2)
    val TextOnDarkMuted = Color(0xFF9DB3A6)
    val TextCook = Color(0xFFFFFFFF)
    val TextCookMuted = Color(0xFFB3B3B3)
    val TextOnSheetMuted = Color(0xFF6B6459)

    // Borders
    val BorderHairline = Color(0xFFE6DFD2)
    val BorderOnDark = TextOnDark.copy(alpha = 0.14f)
    val BorderCook = Color(0xFF3A3A3A)

    // Accents
    val AccentOchre = Color(0xFFD9A441)
    val AccentCrimson = Color(0xFFA8324A)
    val AccentBlue = Color(0xFF2F4B8F)
    val AccentPale = Color(0xFFEFE3B0)

    /** 100deg linear ramp. Reserved for the single regeneration action. */
    val AccentGradient = listOf(AccentOchre, AccentCrimson, AccentBlue, AccentPale)

    // Semantic
    val Success = Color(0xFF3F7D5A)
    val Warning = Color(0xFFC08A2E)
    val Danger = Color(0xFFA8324A)

    /** DESIGN.md component token: disabled content at 38% of its enabled colour. */
    const val DisabledAlpha = 0.38f

    /** DESIGN.md component token: disabled container at 12% of the action fill. */
    const val DisabledContainerAlpha = 0.12f

    /** Overlay scrim for cook-mode sheets and confirmations. */
    val Scrim = Color(0x990D0D0D)
}
