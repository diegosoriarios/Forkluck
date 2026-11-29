package app.forkluck.ui.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeViewModelTest {

    private fun viewModel(store: HomeRequestStore = HomeRequestStore()) = HomeViewModel(store)

    @Test
    fun blankQuestionIsRejectedAndNothingIsRecorded() {
        val store = HomeRequestStore()
        val viewModel = viewModel(store)

        assertNull(viewModel.submit())
        assertNotNull(viewModel.state.value.errorMessage)
        assertNull(store.last())
    }

    @Test
    fun submitTrimsAndRecordsTheRequest() {
        val store = HomeRequestStore()
        val viewModel = viewModel(store)

        viewModel.onQueryChange("  chicken  ")
        viewModel.onPantrySubmit()
        viewModel.onOpenPantryEditor()
        viewModel.onPantryDraftChange("garlic")
        viewModel.onPantrySubmit()

        val craving = viewModel.submit()
        assertEquals("chicken", craving)

        val recorded = assertNotNull(store.last())
        assertEquals("chicken", recorded.craving)
        assertEquals(listOf("garlic"), recorded.pantry)
    }

    @Test
    fun typingClearsThePreviousError() {
        val viewModel = viewModel()

        viewModel.submit()
        assertNotNull(viewModel.state.value.errorMessage)

        viewModel.onQueryChange("pasta")
        assertNull(viewModel.state.value.errorMessage)
        assertTrue(viewModel.state.value.canSubmit)
    }

    @Test
    fun pantryItemsCanBeAddedAndRemoved() {
        val viewModel = viewModel()

        viewModel.onOpenPantryEditor()
        viewModel.onPantryDraftChange("  garlic ")
        viewModel.onPantrySubmit()

        assertEquals(listOf("garlic"), viewModel.state.value.pantry)
        assertTrue(!viewModel.state.value.isPantryEditorOpen)

        viewModel.onRemovePantry("garlic")
        assertTrue(viewModel.state.value.pantry.isEmpty())
    }
}
