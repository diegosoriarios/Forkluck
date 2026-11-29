package app.forkluck.ui.cook

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryRecipeRepository
import app.forkluck.core.data.repository.RecipeRequest
import app.forkluck.core.data.repository.variantsOrNull
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CookViewModelTest : MainDispatcherTestCase() {

    private val repository = InMemoryRecipeRepository(delayMillis = 0L)

    private suspend fun variant() = assertNotNull(
        repository.twoVariants(RecipeRequest("chicken")).variantsOrNull()?.first,
    )

    private suspend fun loadedViewModel(): CookViewModel {
        val viewModel = CookViewModel(repository)
        viewModel.load(variant().id)
        return viewModel
    }

    @Test
    fun loadsTheFirstStepWithItsTimer() = runTest(dispatcher) {
        val viewModel = loadedViewModel()

        viewModel.state.test {
            val state = awaitMatching { it.variant != null }
            assertEquals(0, state.stepIndex)
            assertEquals(1, state.stepIndex + 1)
            assertEquals(4, state.stepCount)
            assertNotNull(state.timer)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun stepsAdvanceAndResetTheTimer() = runTest(dispatcher) {
        val viewModel = loadedViewModel()

        viewModel.state.test {
            awaitMatching { it.variant != null }
            viewModel.onNext()
            val second = awaitMatching { it.stepIndex == 1 }
            assertTrue(!second.isFirstStep)

            viewModel.onPrevious()
            assertEquals(0, awaitMatching { it.stepIndex == 0 }.stepIndex)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun timerStartsCountsDownAndPauses() = runTest(dispatcher) {
        val viewModel = loadedViewModel()

        viewModel.state.test {
            val initial = awaitMatching { it.timer != null }
            val total = assertNotNull(initial.timer).remainingSeconds
            assertTrue(total > 0)

            viewModel.onToggleTimer()
            assertTrue(awaitMatching { it.timer?.isRunning == true }.timer!!.isRunning)

            scheduler.advanceTimeBy(1_000)
            scheduler.runCurrent()

            val ticked = awaitMatching { it.timer?.remainingSeconds == total - 1 }
            assertTrue(ticked.timer!!.isRunning)

            viewModel.onToggleTimer()
            assertTrue(!awaitMatching { it.timer?.isRunning == false }.timer!!.isRunning)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun checklistTogglesIngredients() = runTest(dispatcher) {
        val viewModel = loadedViewModel()

        viewModel.state.test {
            val state = awaitMatching { it.variant != null }
            val ingredient = assertNotNull(state.variant).ingredients.first().name

            viewModel.onToggleChecklist()
            assertTrue(awaitMatching { it.isChecklistOpen }.isChecklistOpen)

            viewModel.onToggleIngredient(ingredient)
            assertTrue(awaitMatching { ingredient in it.checkedIngredients }.checkedIngredients.contains(ingredient))

            viewModel.onCloseChecklist()
            assertTrue(!awaitMatching { !it.isChecklistOpen }.isChecklistOpen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun exitAsksForConfirmation() = runTest(dispatcher) {
        val viewModel = loadedViewModel()

        viewModel.state.test {
            awaitMatching { it.variant != null }

            viewModel.onExitRequested()
            assertTrue(awaitMatching { it.showExitConfirmation }.showExitConfirmation)

            viewModel.onCancelExit()
            assertTrue(!awaitMatching { !it.showExitConfirmation }.showExitConfirmation)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun unknownVariantFails() = runTest(dispatcher) {
        val viewModel = CookViewModel(repository)

        viewModel.state.test {
            viewModel.load("not-a-variant")
            assertTrue(awaitMatching { it.failed }.failed)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
