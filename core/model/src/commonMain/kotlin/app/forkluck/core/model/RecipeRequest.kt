package app.forkluck.core.model

/**
 * What the Decide screen sends to the backend: a craving, optional fridge contents, and the
 * ceilings onboarding collected.
 */
data class RecipeRequest(
    val craving: String,
    val pantry: List<String> = emptyList(),
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val maxCalories: Int? = null,
    val maxMinutes: Int? = null,
    val householdSize: Int = UserPreferences.DefaultHouseholdSize,
    /**
     * Variant ids the caller has just seen. Repositories use this to return a different pair for
     * "show me two more"; it is empty for a first search.
     */
    val excludedVariantIds: Set<String> = emptySet(),
) {

    fun normalized(): RecipeRequest = copy(
        craving = craving.trim(),
        pantry = pantry
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct(),
        maxCalories = maxCalories?.coerceIn(UserPreferences.CalorieRange),
        maxMinutes = maxMinutes?.coerceIn(UserPreferences.MinuteRange),
        householdSize = householdSize.coerceIn(UserPreferences.HouseholdRange),
    )

    val isEmptyCraving: Boolean get() = craving.isBlank()
}
