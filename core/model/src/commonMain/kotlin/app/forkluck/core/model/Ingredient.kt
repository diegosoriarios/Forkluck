package app.forkluck.core.model

/**
 * One ingredient line. [quantity] is a display string ("2 tbsp", "to taste") so the model never
 * forces a unit system before the recipe scaler exists.
 */
data class Ingredient(
    val name: String,
    val quantity: String,
    val note: String? = null,
)
