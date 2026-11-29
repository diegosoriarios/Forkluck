package app.forkluck.core.data.fake

import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.RecipeSearchResult
import app.forkluck.core.model.Difficulty
import app.forkluck.core.model.Ingredient
import app.forkluck.core.model.Recipe
import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.Step
import app.forkluck.core.model.TwoVariants
import app.forkluck.core.model.VariantStrategy
import kotlinx.coroutines.delay

/**
 * Curated offline pairs so the whole UI can be built and demoed before the backend exists.
 *
 * The selection is deterministic per craving so tests and screenshots are stable. [delayMillis]
 * simulates the network so the loading skeleton is visible in debug builds; tests pass zero.
 */
class InMemoryRecipeRepository(
    private val pairs: List<TwoVariants> = SampleCatalog.pairs,
    private val delayMillis: Long = 450L,
) : RecipeRepository {

    override suspend fun twoVariants(request: RecipeRequest): RecipeSearchResult {
        val normalized = request.normalized()
        if (normalized.isEmptyCraving) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.InvalidRequest)
        }
        if (pairs.isEmpty()) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.NoVariants)
        }

        if (delayMillis > 0L) delay(delayMillis)

        val available = if (normalized.excludedVariantIds.isEmpty()) {
            pairs
        } else {
            pairs
                .filter { pair -> pair.all.none { it.id in normalized.excludedVariantIds } }
                .ifEmpty { pairs }
        }

        val index = (normalized.craving.lowercase().hashCode() and Int.MAX_VALUE) % available.size
        return RecipeSearchResult.Two(available[index])
    }

    override suspend fun variant(variantId: String): RecipeVariant? =
        SampleCatalog.find(variantId)
}

private object SampleCatalog {

    fun find(variantId: String): RecipeVariant? =
        pairs.asSequence()
            .flatMap { it.all.asSequence() }
            .firstOrNull { it.id == variantId }

    val pairs: List<TwoVariants> = listOf(
        TwoVariants(
            first = lemonChicken(calories = 412, minutes = 32, strategy = VariantStrategy.FewerCalories),
            second = lemonChicken(calories = 604, minutes = 18, strategy = VariantStrategy.Faster),
        ),
        TwoVariants(
            first = tomatoPasta(calories = 486, minutes = 25, strategy = VariantStrategy.FewerCalories),
            second = tomatoPasta(calories = 640, minutes = 14, strategy = VariantStrategy.Faster),
        ),
        TwoVariants(
            first = salmonBowl(calories = 528, minutes = 30, strategy = VariantStrategy.FewerCalories),
            second = salmonBowl(calories = 692, minutes = 16, strategy = VariantStrategy.Faster),
        ),
    )

    private fun lemonChicken(
        calories: Int,
        minutes: Int,
        strategy: VariantStrategy,
    ): RecipeVariant {
        val lighter = strategy == VariantStrategy.FewerCalories
        return RecipeVariant(
            id = if (lighter) "lemon-chicken-lighter" else "lemon-chicken-faster",
            recipe = Recipe(
                id = "recipe-lemon-chicken",
                name = "Lemon herb chicken",
                servings = 2,
                imageCaption = "Lemon herb chicken",
            ),
            strategy = strategy,
            calories = calories,
            totalMinutes = minutes,
            difficulty = Difficulty.Easy,
            ingredients = if (lighter) {
                listOf(
                    Ingredient("Chicken thighs, boneless and skinless", "500 g"),
                    Ingredient("Lemon", "1", "zest and juice"),
                    Ingredient("Garlic", "2 cloves", "crushed"),
                    Ingredient("Dried oregano", "1 tsp"),
                    Ingredient("Olive oil", "1 tsp"),
                    Ingredient("Salt and black pepper", "to taste"),
                )
            } else {
                listOf(
                    Ingredient("Chicken thighs, boneless", "500 g"),
                    Ingredient("Lemon", "1", "juice only"),
                    Ingredient("Garlic", "2 cloves", "crushed"),
                    Ingredient("Runny honey", "1 tbsp"),
                    Ingredient("Olive oil", "1 tbsp"),
                    Ingredient("Salt and black pepper", "to taste"),
                )
            },
            steps = if (lighter) {
                listOf(
                    Step(1, "Zest the lemon, then whisk the zest, half the juice, garlic and oregano into the olive oil.", 3),
                    Step(2, "Coat the thighs and leave them while a grill pan heats until it just smokes.", 10),
                    Step(3, "Grill for 6–7 minutes a side, until the juices run clear.", 14),
                    Step(4, "Rest for two minutes, slice, and spoon over the remaining lemon juice.", 2),
                )
            } else {
                listOf(
                    Step(1, "Butterfly the thighs so they cook flat, and season both sides.", 3),
                    Step(2, "Sear in the oil over high heat for 4 minutes without moving them.", 4),
                    Step(3, "Turn, add garlic, lemon juice and honey, and glaze for 4 minutes.", 4),
                    Step(4, "Rest for two minutes, then slice against the grain.", 2),
                )
            },
            differentiator = if (lighter) "grilled, no oil" else "one pan, 18 minutes",
            rationale = if (lighter) {
                "Skinless thighs grilled over lemon and oregano, with oil cut to a single teaspoon. " +
                    "It lands 192 kcal below the glazed version and still gets to the table in half an hour."
            } else {
                "Same flavour profile, cooked hot and fast in one pan with the marinade turned into a glaze. " +
                    "Fourteen minutes faster than grilling, at the cost of the honey and a little more oil."
            },
        )
    }

    private fun tomatoPasta(
        calories: Int,
        minutes: Int,
        strategy: VariantStrategy,
    ): RecipeVariant {
        val lighter = strategy == VariantStrategy.FewerCalories
        return RecipeVariant(
            id = if (lighter) "tomato-pasta-lighter" else "tomato-pasta-faster",
            recipe = Recipe(
                id = "recipe-tomato-pasta",
                name = "Tomato basil pasta",
                servings = 2,
                imageCaption = "Tomato basil pasta",
            ),
            strategy = strategy,
            calories = calories,
            totalMinutes = minutes,
            difficulty = Difficulty.Easy,
            ingredients = if (lighter) {
                listOf(
                    Ingredient("Spaghetti", "180 g"),
                    Ingredient("Passata", "400 g"),
                    Ingredient("Garlic", "3 cloves", "sliced"),
                    Ingredient("Chilli flakes", "a pinch"),
                    Ingredient("Fresh basil", "a handful"),
                    Ingredient("Olive oil", "1 tbsp"),
                )
            } else {
                listOf(
                    Ingredient("Rigatoni", "200 g"),
                    Ingredient("Cherry tomatoes", "250 g", "halved"),
                    Ingredient("Garlic", "3 cloves", "sliced"),
                    Ingredient("Mascarpone", "2 tbsp"),
                    Ingredient("Fresh basil", "a handful"),
                    Ingredient("Olive oil", "1 tbsp"),
                )
            },
            steps = if (lighter) {
                listOf(
                    Step(1, "Boil the spaghetti in well-salted water until just shy of al dente.", 9),
                    Step(2, "Soften the garlic and chilli in the oil, then add the passata and simmer.", 8),
                    Step(3, "Finish the pasta in the sauce with a splash of cooking water.", 2),
                    Step(4, "Tear in the basil off the heat and serve.", 1),
                )
            } else {
                listOf(
                    Step(1, "Start the rigatoni and reserve a mug of the water.", 8),
                    Step(2, "Blister the tomatoes and garlic in the oil in one pot.", 4),
                    Step(3, "Stir in the mascarpone and drained pasta with a splash of water.", 2),
                    Step(4, "Tear in the basil and serve straight from the pot.", 1),
                )
            },
            differentiator = if (lighter) "no cream, basil finish" else "one-pot, 14 minutes",
            rationale = if (lighter) {
                "A passata sauce with a single tablespoon of oil replaces the mascarpone finish. " +
                    "It is 154 kcal lighter and only ten minutes behind the one-pot version."
            } else {
                "Everything happens in one pot: blistered tomatoes, mascarpone and pasta. " +
                    "It is 154 kcal richer than the passata version and eleven minutes quicker."
            },
        )
    }

    private fun salmonBowl(
        calories: Int,
        minutes: Int,
        strategy: VariantStrategy,
    ): RecipeVariant {
        val lighter = strategy == VariantStrategy.FewerCalories
        return RecipeVariant(
            id = if (lighter) "salmon-bowl-lighter" else "salmon-bowl-faster",
            recipe = Recipe(
                id = "recipe-salmon-bowl",
                name = "Salmon rice bowl",
                servings = 2,
                imageCaption = "Salmon rice bowl",
            ),
            strategy = strategy,
            calories = calories,
            totalMinutes = minutes,
            difficulty = Difficulty.Medium,
            ingredients = if (lighter) {
                listOf(
                    Ingredient("Salmon fillets", "2"),
                    Ingredient("Brown rice", "150 g"),
                    Ingredient("Cucumber", "1/2", "ribboned"),
                    Ingredient("Soy sauce", "1 tbsp", "low sodium"),
                    Ingredient("Rice vinegar", "1 tbsp"),
                    Ingredient("Sesame seeds", "1 tsp"),
                )
            } else {
                listOf(
                    Ingredient("Salmon fillets", "2"),
                    Ingredient("Jasmine rice", "150 g"),
                    Ingredient("Cucumber", "1/2", "ribboned"),
                    Ingredient("Sriracha mayo", "2 tbsp"),
                    Ingredient("Soy sauce", "1 tbsp"),
                    Ingredient("Sesame seeds", "1 tsp"),
                )
            },
            steps = if (lighter) {
                listOf(
                    Step(1, "Simmer the brown rice until tender and keep it covered.", 22),
                    Step(2, "Steam the salmon over the rice for the last eight minutes.", 8),
                    Step(3, "Dress the cucumber with vinegar and soy, then flake the salmon over the rice.", 2),
                    Step(4, "Scatter sesame seeds and serve.", 1),
                )
            } else {
                listOf(
                    Step(1, "Cook the jasmine rice in the microwave while the pan heats.", 10),
                    Step(2, "Sear the salmon skin-side down for four minutes, then flip.", 6),
                    Step(3, "Build the bowls with rice, cucumber and flaked salmon.", 2),
                    Step(4, "Drizzle with sriracha mayo and sesame seeds.", 1),
                )
            },
            differentiator = if (lighter) "brown rice, steamed" else "seared, sriracha mayo",
            rationale = if (lighter) {
                "Brown rice and steamed salmon with a vinegar dressing instead of mayo. " +
                    "It is 164 kcal lighter than the seared bowl and only fourteen minutes slower."
            } else {
                "Seared salmon and jasmine rice with sriracha mayo, ready in sixteen minutes. " +
                    "It is 164 kcal richer than the steamed version but saves a quarter of an hour."
            },
        )
    }
}
