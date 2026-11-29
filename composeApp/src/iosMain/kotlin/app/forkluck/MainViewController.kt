package app.forkluck

import androidx.compose.ui.window.ComposeUIViewController
import app.forkluck.core.data.config.ApiConfig
import platform.UIKit.UIViewController

/**
 * iOS entry point. Secrets arrive from the app bundle (Info.plist, filled from the local xcconfig)
 * and are handed to the shared data layer, which stays offline until they are present.
 */
fun MainViewController(
    supabaseUrl: String,
    supabaseAnonKey: String,
    useRemoteRecipes: Boolean,
    appVersion: String,
    revenueCatApiKey: String,
): UIViewController = ComposeUIViewController {
    App(
        apiConfig = ApiConfig(
            supabaseUrl = supabaseUrl,
            supabaseAnonKey = supabaseAnonKey,
            useRemoteRecipes = useRemoteRecipes,
        ),
        appVersion = appVersion,
        revenueCatApiKey = revenueCatApiKey,
    )
}
