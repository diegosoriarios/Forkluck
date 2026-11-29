package app.forkluck.ui.results

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.data.fake.InMemoryRecipeRepository
import app.forkluck.ui.home.HomeRequest
import app.forkluck.ui.home.HomeRequestStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ResultsViewModelTest : MainDispatcherTestCase() {

    private fun viewModel(
        craving: String = "chicken",
        requests: HomeRequestStore = HomeRequestStore(),
        recipes: InMemoryRecipeRepository = InMemoryRecipeRepository(delayMillis = 0L),
    ) = ResultsViewModel(
        craving = craving,
        requests = requests,
        recipes = recipes,
        preferences = InMemoryPreferencesRepository(),
    )

    @Test
    fun producesExactlyTwoVariantsAndAToken() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            val state = awaitMatching { it.phase == ResultsPhase.Results }
            val pair = assertNotNull(state.pair)
            assertEquals(2, pair.all.size)
            assertNotEquals(pair.first.id, pair.second.id)
            assertEquals(1, state.searchToken)
            assertTrue(pair.first.calories <= pair.second.calories)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun regenerateAsksForAPairThatWasNotSeen() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            val first = awaitMatching { it.phase == ResultsPhase.Results }
            val firstIds = assertNotNull(first.pair).all.map { it.id }.toSet()

            viewModel.onRegenerate()
            val second = awaitMatching { it.phase == ResultsPhase.Results && it.searchToken == 2 }
            val secondIds = assertNotNull(second.pair).all.map { it.id }.toSet()

            assertNotEquals(firstIds, secondIds)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun resultsUseTheCravingAndPantryFromHome() = runTest(dispatcher) {
        val requests = HomeRequestStore().apply {
            put(HomeRequest(craving = "pasta", pantry = listOf("garlic")))
        }
        val viewModel = viewModel(craving = "pasta", requests = requests)

        viewModel.state.test {
            val state = awaitMatching { it.phase == ResultsPhase.Results }
            assertEquals("pasta", state.craving)
            assertNotNull(state.pair)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun aMissingStoredRequestStillSearchesTheRouteCraving() = runTest(dispatcher) {
        val viewModel = viewModel(craving = "soup", requests = HomeRequestStore())

        viewModel.state.test {
            val state = awaitMatching { it.phase == ResultsPhase.Results }
            assertEquals("soup", state.craving)
            assertNotNull(state.pair)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
