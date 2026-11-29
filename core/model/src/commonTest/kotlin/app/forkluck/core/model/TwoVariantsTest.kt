package app.forkluck.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class TwoVariantsTest {

    @Test
    fun alwaysExposesExactlyTwo() {
        val two = TwoVariants(variant("a", calories = 400), variant("b", calories = 600))

        assertEquals(2, two.all.size)
        assertEquals("a", two.all[0].id)
        assertEquals("b", two.all[1].id)
        assertEquals(two.first to two.second, two.asPair)
    }

    @Test
    fun mapsBothSides() {
        val two = TwoVariants(variant("a", calories = 400), variant("b", calories = 600))

        val names = two.map { it.recipe.name }

        assertEquals("Dish a" to "Dish b", names)
    }

    @Test
    fun deltasCompareFirstToSecond() {
        val two = TwoVariants(
            variant("a", calories = 400, minutes = 30),
            variant("b", calories = 600, minutes = 18),
        )

        assertEquals(-200, two.calorieDelta)
        assertEquals(12, two.minuteDelta)
    }

    @Test
    fun orderedPlacesLowerCaloriesFirst() {
        val ordered = TwoVariants.ordered(
            a = variant("heavy", calories = 700),
            b = variant("light", calories = 400),
        )

        assertEquals("light", ordered.first.id)
        assertEquals("heavy", ordered.second.id)
    }

    private fun variant(
        id: String,
        calories: Int,
        minutes: Int = 20,
    ): RecipeVariant = RecipeVariant(
        id = id,
        recipe = Recipe(
            id = "recipe-$id",
            name = "Dish $id",
            servings = 2,
            imageCaption = "Dish $id",
        ),
        strategy = VariantStrategy.FewerCalories,
        calories = calories,
        totalMinutes = minutes,
        difficulty = Difficulty.Easy,
        ingredients = emptyList(),
        steps = emptyList(),
        differentiator = "",
        rationale = "",
    )
}
