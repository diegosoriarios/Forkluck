package app.forkluck.core.data.remote

import app.forkluck.core.model.Difficulty
import app.forkluck.core.model.Ingredient
import app.forkluck.core.model.Recipe
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.Step
import app.forkluck.core.model.VariantStrategy

/**
 * DTO to domain mapping. Returns null when a row cannot satisfy the model, and the repository
 * turns that into [app.forkluck.core.data.repository.RecipeSearchFailure.Malformed].
 */
internal fun SupabaseVariantDto.toModel(): RecipeVariant? {
    if (id.isBlank() || recipeId.isBlank() || recipeName.isBlank()) return null
    if (servings <= 0 || calories <= 0 || totalMinutes <= 0) return null

    val parsedStrategy = strategy.toVariantStrategy() ?: return null
    val parsedDifficulty = difficulty.toDifficulty() ?: return null

    return RecipeVariant(
        id = id,
        recipe = Recipe(
            id = recipeId,
            name = recipeName,
            servings = servings,
            imageCaption = photoCaption?.takeIf { it.isNotBlank() } ?: recipeName,
        ),
        strategy = parsedStrategy,
        calories = calories,
        totalMinutes = totalMinutes,
        difficulty = parsedDifficulty,
        ingredients = ingredients.map {
            Ingredient(name = it.name, quantity = it.quantity, note = it.note?.takeIf { note -> note.isNotBlank() })
        },
        steps = steps.map {
            Step(number = it.number, instruction = it.instruction, durationMinutes = it.durationMinutes)
        },
        differentiator = differentiator,
        rationale = rationale,
    )
}

internal fun String.toVariantStrategy(): VariantStrategy? = when (lowercase()) {
    "faster", "quick", "quickest" -> VariantStrategy.Faster
    "lighter", "low_cal", "lower_calories", "fewer_calories" -> VariantStrategy.FewerCalories
    else -> null
}

internal fun String.toDifficulty(): Difficulty? = when (lowercase()) {
    "easy" -> Difficulty.Easy
    "medium", "moderate" -> Difficulty.Medium
    "hard", "advanced" -> Difficulty.Hard
    else -> null
}
