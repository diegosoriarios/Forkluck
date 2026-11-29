package app.forkluck.core.model

/**
 * Multi-select onboarding chips. Values express both diets and the common allergen exclusions the
 * MVP supports; there is no free-text allergy field yet.
 */
enum class DietaryPreference {
    Vegetarian,
    Vegan,
    Pescatarian,
    GlutenFree,
    DairyFree,
    NutFree,
}
