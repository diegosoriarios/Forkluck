package app.forkluck.ui.decide

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.data.fake.InMemoryRecipeRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DecideViewModelTest : MainDispatcherTestCase() {

    private fun viewModel() = DecideViewModel(
        recipes = InMemoryRecipeRepository(delayMillis = 0L),
        preferences = InMemoryPreferencesRepository(),
    )

    @Test
    fun idleStateLoadsTwoSuggestions() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            val state = awaitMatching { it.suggestions.isNotEmpty() }
            assertEquals(2, state.suggestions.size)
            assertEquals(DecidePhase.Idle, state.phase)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun searchProducesExactlyTwoVariantsAndAToken() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            viewModel.onQueryChange("chicken")
            viewModel.onSubmit()

            val state = awaitMatching { it.phase == DecidePhase.Results }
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
            viewModel.onQueryChange("chicken")
            viewModel.onSubmit()
            val first = awaitMatching { it.phase == DecidePhase.Results }
            val firstIds = assertNotNull(first.pair).all.map { it.id }.toSet()

            viewModel.onRegenerate()
            val second = awaitMatching { it.phase == DecidePhase.Results && it.searchToken == 2 }
            val secondIds = assertNotNull(second.pair).all.map { it.id }.toSet()

            assertNotEquals(firstIds, secondIds)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun blankQueryIsRejectedExplicitly() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onSubmit()

        viewModel.state.test {
            val state = awaitMatching { it.phase == DecidePhase.Error }
            assertNotNull(state.failureMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun pantryItemsCanBeAddedAndRemoved() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onOpenPantryEditor()
        viewModel.onPantryDraftChange("  garlic ")
        viewModel.onPantrySubmit()

        assertEquals(listOf("garlic"), viewModel.state.value.pantry)
        assertTrue(viewModel.state.value.isPantryEditorOpen.not())

        viewModel.onRemovePantry("garlic")
        assertTrue(viewModel.state.value.pantry.isEmpty())
    }

    @Test
    fun suggestionsLoadWithoutACountingSearch() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            val idle = awaitMatching { it.suggestions.isNotEmpty() }
            viewModel.onSelectSuggestion(0)

            val selected = awaitMatching { it.phase == DecidePhase.Results }
            assertNotNull(selected.pair)
            assertEquals(0, selected.searchToken)
            assertEquals(2, idle.suggestions.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
