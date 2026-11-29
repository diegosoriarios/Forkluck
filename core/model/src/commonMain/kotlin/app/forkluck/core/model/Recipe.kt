package app.forkluck.core.model

/**
 * The dish itself. Two [RecipeVariant]s can point at the same recipe when the app shows "lighter"
 * and "faster" renditions of one dish.
 */
data class Recipe(
    val id: String,
    val name: String,
    val servings: Int,
    val imageCaption: String,
)
