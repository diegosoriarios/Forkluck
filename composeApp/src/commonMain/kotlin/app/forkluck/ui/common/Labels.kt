package app.forkluck.ui.common

import app.forkluck.core.model.DietaryPreference

/**
 * Human labels for the diet chips. Kept out of the model so the domain never carries display copy.
 */
internal fun DietaryPreference.label(): String = when (this) {
    DietaryPreference.Vegetarian -> "Vegetarian"
    DietaryPreference.Vegan -> "Vegan"
    DietaryPreference.Pescatarian -> "Pescatarian"
    DietaryPreference.GlutenFree -> "Gluten free"
    DietaryPreference.DairyFree -> "Dairy free"
    DietaryPreference.NutFree -> "Nut free"
}
