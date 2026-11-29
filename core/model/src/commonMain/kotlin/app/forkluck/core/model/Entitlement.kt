package app.forkluck.core.model

enum class EntitlementTier {
    Free,
    Pro,
}

/**
 * Cached mirror of the store entitlement. The live, possibly-unknown state lives in
 * `:core:subscriptions`; this is what can be persisted and replayed at launch.
 */
data class Entitlement(
    val tier: EntitlementTier = EntitlementTier.Free,
    val isActive: Boolean = false,
    val productId: String? = null,
    val expiresAtEpochMillis: Long? = null,
) {
    val isPro: Boolean get() = tier == EntitlementTier.Pro && isActive

    companion object {
        val Free = Entitlement()
    }
}
