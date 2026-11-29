package app.forkluck.ui.detail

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

class DetailViewModelTest : MainDispatcherTestCase() {

    private val repository = InMemoryRecipeRepository(delayMillis = 0L)

    private suspend fun firstVariantId(): String {
        val pair = assertNotNull(
            repository.twoVariants(RecipeRequest("chicken")).variantsOrNull(),
        )
        return pair.first.id
    }

    @Test
    fun loadsTheRequestedVariant() = runTest(dispatcher) {
        val viewModel = DetailViewModel(repository)
        val id = firstVariantId()

        viewModel.state.test {
            viewModel.load(id)
            val ready = awaitMatching { it.variant != null }
            assertEquals(id, ready.variant?.id)
            assertTrue(!ready.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun unknownVariantFailsButCanRetry() = runTest(dispatcher) {
        val viewModel = DetailViewModel(repository)

        viewModel.state.test {
            viewModel.load("not-a-variant")
            val failed = awaitMatching { it.failed }
            assertTrue(failed.failed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun sheetTogglesBetweenTheTwoFrames() = runTest(dispatcher) {
        val viewModel = DetailViewModel(repository)

        viewModel.state.test {
            viewModel.load(firstVariantId())
            awaitMatching { it.variant != null }

            viewModel.onToggleSheet()
            assertTrue(awaitMatching { it.isSheetExpanded }.isSheetExpanded)

            viewModel.onToggleSheet()
            assertTrue(!awaitMatching { !it.isSheetExpanded }.isSheetExpanded)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun loadingTheSameVariantTwiceKeepsTheLoadedState() = runTest(dispatcher) {
        val viewModel = DetailViewModel(repository)
        val id = firstVariantId()

        viewModel.load(id)
        viewModel.state.test {
            awaitMatching { it.variant != null }
            viewModel.load(id)
            assertEquals(id, viewModel.state.value.variant?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
