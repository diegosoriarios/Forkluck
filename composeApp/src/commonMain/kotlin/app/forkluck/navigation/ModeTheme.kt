package app.forkluck.navigation

import androidx.compose.runtime.Composable
import app.forkluck.core.designsystem.theme.ForkluckCookTheme
import app.forkluck.core.designsystem.theme.ForkluckDecideTheme
import app.forkluck.core.designsystem.theme.ForkluckDetailTheme
import app.forkluck.core.designsystem.token.ForkluckMode

/**
 * The destination-to-mode switch. Every entry in the graph goes through this wrapper, so a screen
 * can never render on the wrong ground.
 */
@Composable
internal fun ModeTheme(
    mode: ForkluckMode,
    content: @Composable () -> Unit,
) {
    when (mode) {
        ForkluckMode.Decide -> ForkluckDecideTheme(content)
        ForkluckMode.Detail -> ForkluckDetailTheme(content)
        ForkluckMode.Cook -> ForkluckCookTheme(content)
    }
}
