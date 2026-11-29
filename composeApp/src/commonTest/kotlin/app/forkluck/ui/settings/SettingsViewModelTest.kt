package app.forkluck.ui.settings

import app.cash.turbine.test
import app.forkluck.AppInfo
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryAuthRepository
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.model.DietaryPreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest : MainDispatcherTestCase() {

    private fun viewModel(
        preferences: InMemoryPreferencesRepository = InMemoryPreferencesRepository(),
        auth: InMemoryAuthRepository = InMemoryAuthRepository(),
    ) = SettingsViewModel(preferences, auth, AppInfo("0.1.0"))

    @Test
    fun exposesTheBuildVersion() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            assertEquals("0.1.0", awaitMatching { it.appVersion == "0.1.0" }.appVersion)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun dietEditsPersistToPreferences() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = viewModel(preferences)

        viewModel.state.test {
            viewModel.onToggleDiet(DietaryPreference.Vegetarian)
            val state = awaitMatching { DietaryPreference.Vegetarian in it.dietaryPreferences }
            assertTrue(state.dietarySummary.contains("Vegetarian"))
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(preferences.preferences.first().dietaryPreferences.contains(DietaryPreference.Vegetarian))
    }

    @Test
    fun householdEditsPersistToPreferences() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = viewModel(preferences)

        viewModel.state.test {
            viewModel.onSelectHousehold(4)
            assertEquals(4, awaitMatching { it.householdSize == 4 }.householdSize)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(4, preferences.preferences.first().householdSize)
    }

    @Test
    fun editorsOpenAndClose() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.state.test {
            viewModel.onOpenDietEditor()
            assertTrue(awaitMatching { it.isDietEditorOpen }.isDietEditorOpen)
            viewModel.onCloseDietEditor()
            assertTrue(!awaitMatching { !it.isDietEditorOpen }.isDietEditorOpen)

            viewModel.onOpenHouseholdEditor()
            assertTrue(awaitMatching { it.isHouseholdEditorOpen }.isHouseholdEditorOpen)
            viewModel.onCloseHouseholdEditor()
            assertTrue(!awaitMatching { !it.isHouseholdEditorOpen }.isHouseholdEditorOpen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun signOutClearsTheSession() = runTest(dispatcher) {
        val auth = InMemoryAuthRepository()
        auth.signInAnonymously()
        val viewModel = viewModel(auth = auth)

        viewModel.onSignOutRequested()
        assertTrue(viewModel.state.value.isSignOutConfirmationOpen)

        viewModel.onSignOutConfirmed()

        viewModel.state.test {
            assertEquals("Signed out.", awaitMatching { it.message != null }.message)
            cancelAndIgnoreRemainingEvents()
        }
        assertNull(auth.session.first())
    }
}
