package app.forkluck

import androidx.compose.runtime.Composable
import app.forkluck.core.data.config.ApiConfig
import app.forkluck.core.data.di.dataModule
import app.forkluck.core.designsystem.theme.ForkluckDecideTheme
import app.forkluck.core.subscriptions.SubscriptionConfiguration
import app.forkluck.core.subscriptions.subscriptionsModule
import app.forkluck.di.appModule
import app.forkluck.platform.rememberPreferencesStore
import app.forkluck.ui.root.ForkluckRoot
import org.koin.compose.KoinApplication

@Composable
fun App(
    apiConfig: ApiConfig = ApiConfig(),
    appVersion: String = "",
    revenueCatApiKey: String = "",
) {
    val preferencesStore = rememberPreferencesStore()

    KoinApplication(
        application = {
            modules(
                appModule(appVersion),
                dataModule(apiConfig, preferencesStore),
                subscriptionsModule(SubscriptionConfiguration(apiKey = revenueCatApiKey)),
            )
        },
    ) {
        ForkluckDecideTheme {
            ForkluckRoot()
        }
    }
}
