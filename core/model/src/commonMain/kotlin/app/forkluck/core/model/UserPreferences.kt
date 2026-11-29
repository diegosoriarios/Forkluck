package app.forkluck.core.model

import kotlinx.serialization.Serializable

/**
 * Everything onboarding collects. Ranges mirror the DESIGN.md slider bounds; use [coerced] after
 * decoding persisted values so a bad stored value can never break a slider.
 */
@Serializable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val maxCalories: Int = DefaultCalorieCeiling,
    val maxMinutes: Int = DefaultTimeCeiling,
    val householdSize: Int = DefaultHouseholdSize,
    val notificationsEnabled: Boolean = false,
) {

    fun coerced(): UserPreferences = copy(
        maxCalories = maxCalories.coerceIn(CalorieRange),
        maxMinutes = maxMinutes.coerceIn(MinuteRange),
        householdSize = householdSize.coerceIn(HouseholdRange),
    )

    companion object {
        val CalorieRange = 300..900
        val MinuteRange = 10..60
        val HouseholdRange = 1..6

        const val DefaultCalorieCeiling = 600
        const val DefaultTimeCeiling = 30
        const val DefaultHouseholdSize = 2
    }
}
