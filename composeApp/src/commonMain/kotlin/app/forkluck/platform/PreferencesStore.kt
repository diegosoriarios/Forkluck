package app.forkluck.platform

import androidx.compose.runtime.Composable
import app.forkluck.core.data.preferences.KeyValueStore

/**
 * Platform-backed string storage for persisted onboarding answers. Android uses
 * `SharedPreferences`, iOS `NSUserDefaults`; both outlive the process so the questionnaire is only
 * shown on the first launch.
 */
@Composable
expect fun rememberPreferencesStore(): KeyValueStore
