package app.forkluck.core.model

import kotlinx.serialization.Serializable

/**
 * Multi-select onboarding chips. Values express both diets and the common allergen exclusions the
 * MVP supports; there is no free-text allergy field yet.
 */
@Serializable
enum class DietaryPreference {
    Vegetarian,
    Vegan,
    Pescatarian,
    GlutenFree,
    DairyFree,
    NutFree,
}
