package app.forkluck.core.model

/**
 * Minimal session shape. The MVP signs in anonymously, so [isAnonymous] is true until a real
 * account flow exists.
 */
data class AuthSession(
    val userId: String,
    val accessToken: String? = null,
    val isAnonymous: Boolean = true,
)
