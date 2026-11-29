package app.forkluck.core.data.fake

import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.failureOrNull
import app.forkluck.core.data.repository.variantsOrNull
import app.forkluck.core.model.RecipeRequest
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class InMemoryRecipeRepositoryTest {

    @Test
    fun alwaysReturnsExactlyTwoDistinctVariants() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)

        for (craving in listOf("chicken", "pasta", "fish", "something nobody has cooked")) {
            val variants = assertNotNull(
                repository.twoVariants(RecipeRequest(craving = craving)).variantsOrNull(),
            )

            assertEquals(2, variants.all.size)
            assertNotEquals(variants.first.id, variants.second.id)
        }
    }

    @Test
    fun blankCravingIsRejected() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)

        val result = repository.twoVariants(RecipeRequest(craving = "   "))

        assertEquals(RecipeSearchFailure.InvalidRequest, result.failureOrNull())
    }

    @Test
    fun sameCravingIsDeterministic() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)

        val first = repository.twoVariants(RecipeRequest("chicken")).variantsOrNull()
        val second = repository.twoVariants(RecipeRequest("chicken")).variantsOrNull()

        assertEquals(first, second)
    }

    @Test
    fun lookupFindsBothSidesOfThePair() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)
        val pair = assertNotNull(
            repository.twoVariants(RecipeRequest("chicken")).variantsOrNull(),
        )

        assertEquals(pair.first, repository.variant(pair.first.id))
        assertEquals(pair.second, repository.variant(pair.second.id))
    }

    @Test
    fun lookupReturnsNullForAnUnknownId() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)

        assertNull(repository.variant("not-a-variant"))
    }

    @Test
    fun regenerateExcludesThePairJustSeen() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)
        val first = assertNotNull(
            repository.twoVariants(RecipeRequest("chicken")).variantsOrNull(),
        )

        val second = assertNotNull(
            repository.twoVariants(
                RecipeRequest(
                    craving = "chicken",
                    excludedVariantIds = first.all.map { it.id }.toSet(),
                ),
            ).variantsOrNull(),
        )

        assertNotEquals(
            first.all.map { it.id }.toSet(),
            second.all.map { it.id }.toSet(),
        )
    }

    @Test
    fun pantryAndPreferencesDoNotBreakThePair() = runTest {
        val repository = InMemoryRecipeRepository(delayMillis = 0L)

        val result = repository.twoVariants(
            RecipeRequest(
                craving = "pasta",
                pantry = listOf(" garlic ", "", "olive oil"),
                maxCalories = 700,
                maxMinutes = 25,
                householdSize = 4,
            ),
        )

        assertNotNull(result.variantsOrNull())
    }
}
