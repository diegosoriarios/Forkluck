package app.forkluck.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.forkluck.core.data.preferences.KeyValueStore
import platform.Foundation.NSUserDefaults

@Composable
actual fun rememberPreferencesStore(): KeyValueStore = remember {
    val defaults = NSUserDefaults.standardUserDefaults
    object : KeyValueStore {
        override fun getString(key: String): String? = defaults.stringForKey(key)

        override fun putString(key: String, value: String) {
            defaults.setObject(value, forKey = key)
        }
    }
}
