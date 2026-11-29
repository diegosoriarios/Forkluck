package app.forkluck.notifications

import androidx.compose.runtime.Composable

/**
 * Thin boundary over the platform notification permission. The ask is framed in the reveal frame
 * as a dinner-time nudge; this controller only performs the OS request.
 */
interface NotificationPermissionController {
    /** Returns true when notifications are allowed (or were already allowed). */
    suspend fun requestPermission(): Boolean
}

@Composable
expect fun rememberNotificationPermissionController(): NotificationPermissionController
