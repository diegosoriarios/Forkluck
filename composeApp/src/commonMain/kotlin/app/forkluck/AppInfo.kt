package app.forkluck

/**
 * Build identity handed to the UI. Supplied by the entry points so the shared layer never reads
 * platform build metadata itself.
 */
data class AppInfo(
    val versionName: String,
)
