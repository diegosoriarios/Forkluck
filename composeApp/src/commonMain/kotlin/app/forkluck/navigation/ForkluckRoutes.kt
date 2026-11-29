package app.forkluck.navigation

import kotlinx.serialization.Serializable

/**
 * Marker for every type-safe destination. It exists only to give [ForkluckNavHost] a typed start
 * destination; it is never serialized, so the concrete route types stay plain @Serializable
 * objects/classes.
 */
interface ForkluckRoute

@Serializable
data object OnboardingWelcomeRoute : ForkluckRoute

@Serializable
data object OnboardingCalorieRoute : ForkluckRoute

@Serializable
data object OnboardingTimeRoute : ForkluckRoute

@Serializable
data object OnboardingDietRoute : ForkluckRoute

@Serializable
data object OnboardingHouseholdRoute : ForkluckRoute

@Serializable
data object OnboardingRevealRoute : ForkluckRoute

@Serializable
data object DecideRoute : ForkluckRoute

@Serializable
data class DetailRoute(val variantId: String) : ForkluckRoute

@Serializable
data class CookRoute(val variantId: String) : ForkluckRoute

@Serializable
data object SettingsRoute : ForkluckRoute
