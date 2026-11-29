package app.forkluck.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.forkluck.core.data.preferences.KeyValueStore

@Composable
actual fun rememberPreferencesStore(): KeyValueStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        val prefs = context.getSharedPreferences("forkluck.preferences", Context.MODE_PRIVATE)
        object : KeyValueStore {
            override fun getString(key: String): String? = prefs.getString(key, null)

            override fun putString(key: String, value: String) {
                prefs.edit().putString(key, value).apply()
            }
        }
    }
}
