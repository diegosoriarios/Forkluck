package app.forkluck.core.data.preferences

/**
 * The smallest persistence boundary the app needs: platform-backed string storage. Android maps it
 * to `SharedPreferences`, iOS to `NSUserDefaults`; tests use an in-memory implementation.
 */
interface KeyValueStore {

    fun getString(key: String): String?

    fun putString(key: String, value: String)
}

/** Process-local implementation, used by tests and previews. */
class InMemoryKeyValueStore(
    initial: Map<String, String> = emptyMap(),
) : KeyValueStore {

    private val values = initial.toMutableMap()

    override fun getString(key: String): String? = values[key]

    override fun putString(key: String, value: String) {
        values[key] = value
    }
}
