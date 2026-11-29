package app.forkluck.ui.profile

import app.cash.turbine.test
import app.forkluck.AppInfo
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryAuthRepository
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.model.DietaryPreference
import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileViewModelTest : MainDispatcherTestCase() {

    private fun viewModel(
        preferences: InMemoryPreferencesRepository = InMemoryPreferencesRepository(),
        auth: InMemoryAuthRepository = InMemoryAuthRepository(),
    ) = ProfileViewModel(preferences, auth, AppInfo("0.1.0"))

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
    fun calorieEditsSnapToTenAndPersist() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = viewModel(preferences)

        viewModel.state.test {
            viewModel.onCalorieChange(487)
            assertEquals(490, awaitMatching { it.maxCalories == 490 }.maxCalories)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(490, preferences.preferences.first().maxCalories)
    }

    @Test
    fun timeEditsSnapToFiveAndPersist() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = viewModel(preferences)

        viewModel.state.test {
            viewModel.onTimeChange(23)
            assertEquals(25, awaitMatching { it.maxMinutes == 25 }.maxMinutes)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(25, preferences.preferences.first().maxMinutes)
    }

    @Test
    fun dinnerNudgePersistsBothOnAndOff() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository(
            UserPreferences(notificationsEnabled = true),
        )
        val viewModel = viewModel(preferences)

        viewModel.state.test {
            assertTrue(awaitMatching { it.notificationsEnabled }.notificationsEnabled)

            viewModel.onNotificationsAnswered(false)
            assertFalse(awaitMatching { !it.notificationsEnabled }.notificationsEnabled)
            cancelAndIgnoreRemainingEvents()
        }

        assertFalse(preferences.preferences.first().notificationsEnabled)
    }

    @Test
    fun signOutReportsSuccess() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onSignOutRequested()
        assertTrue(viewModel.state.value.isSignOutConfirmationOpen)

        viewModel.state.test {
            viewModel.onSignOutConfirmed()
            assertEquals("Signed out.", awaitMatching { it.message != null }.message)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
