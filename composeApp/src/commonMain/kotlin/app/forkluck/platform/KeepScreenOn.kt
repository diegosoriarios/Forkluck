package app.forkluck.platform

import androidx.compose.runtime.Composable

/**
 * Keeps the display awake while cook mode is on screen. Restores the previous platform state when
 * the effect leaves composition.
 */
@Composable
expect fun KeepScreenOnEffect(enabled: Boolean)
