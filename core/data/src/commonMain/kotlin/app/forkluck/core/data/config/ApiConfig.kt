package app.forkluck.core.data.config

/**
 * Environment the app shell hands to the data layer. Values come from local properties or
 * environment variables at build time and are never committed.
 *
 * Remote recipes stay off unless the flag is set *and* both Supabase values are present, so a
 * half-configured build falls back to the in-memory repository instead of failing at launch.
 */
data class ApiConfig(
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val useRemoteRecipes: Boolean = false,
) {
    val isConfigured: Boolean
        get() = supabaseUrl.isNotBlank() && supabaseAnonKey.isNotBlank()

    val remoteRecipesEnabled: Boolean
        get() = useRemoteRecipes && isConfigured
}
