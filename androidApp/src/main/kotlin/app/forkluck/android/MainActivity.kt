package app.forkluck.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.forkluck.App
import app.forkluck.core.data.config.ApiConfig

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App(
                apiConfig = ApiConfig(
                    supabaseUrl = BuildConfig.SUPABASE_URL,
                    supabaseAnonKey = BuildConfig.SUPABASE_ANON_KEY,
                    useRemoteRecipes = BuildConfig.USE_REMOTE_RECIPES,
                ),
                appVersion = BuildConfig.VERSION_NAME,
                revenueCatApiKey = BuildConfig.REVENUECAT_API_KEY,
            )
        }
    }
}
