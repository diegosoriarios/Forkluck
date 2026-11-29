package app.forkluck.core.subscriptions

/**
 * RevenueCat configuration. The API key is the public SDK key for the platform and is injected by
 * the app shell from local properties or the environment, never committed.
 */
data class SubscriptionConfiguration(
    val apiKey: String = "",
    val entitlementIdentifier: String = "pro",
    val appUserId: String? = null,
) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()
}
