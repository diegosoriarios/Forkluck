package app.forkluck.core.designsystem.token

import androidx.compose.ui.text.font.FontFamily

/**
 * The serif face (Fraunces) is reserved for screen titles and recipe names.
 * Platform actuals resolve the bundled font files.
 */
expect fun forkluckSerifFontFamily(): FontFamily

/** Inter carries every functional string, label and figure. */
expect fun forkluckSansFontFamily(): FontFamily
