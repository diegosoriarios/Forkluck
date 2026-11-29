package app.forkluck.ui.onboarding

import app.cash.turbine.test
import app.forkluck.MainDispatcherTestCase
import app.forkluck.awaitMatching
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.model.DietaryPreference
import app.forkluck.core.model.UserPreferences
import app.forkluck.ui.onboarding.calorie.CalorieCeilingViewModel
import app.forkluck.ui.onboarding.diet.DietAllergiesViewModel
import app.forkluck.ui.onboarding.household.HouseholdSizeViewModel
import app.forkluck.ui.onboarding.time.TimeCeilingViewModel
import app.forkluck.ui.onboarding.welcome.WelcomeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WelcomeViewModelTest : MainDispatcherTestCase() {

    @Test
    fun exposesTheWelcomeCopy() = runTest(dispatcher) {
        val viewModel = WelcomeViewModel()

        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.headline.isNotBlank())
            assertTrue(state.promise.isNotBlank())
            assertTrue(state.ctaLabel.isNotBlank())
            cancelAndIgnoreRemainingEvents()
        }
    }
}

class CalorieCeilingViewModelTest : MainDispatcherTestCase() {

    @Test
    fun readsAndPersistsTheCeiling() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository(UserPreferences(maxCalories = 700))
        val viewModel = CalorieCeilingViewModel(preferences)

        viewModel.state.test {
            assertEquals(700, awaitMatching { it.value == 700 }.value)

            viewModel.onValueChange(1_500)
            assertEquals(900, awaitMatching { it.value == 900 }.value)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(900, preferences.preferences.first().maxCalories)
    }

    @Test
    fun valuesRoundToTenKcalSteps() = runTest(dispatcher) {
        val viewModel = CalorieCeilingViewModel(InMemoryPreferencesRepository())

        viewModel.state.test {
            viewModel.onValueChange(614)
            assertEquals(610, awaitMatching { it.value == 610 }.value)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

class TimeCeilingViewModelTest : MainDispatcherTestCase() {

    @Test
    fun clampsAndPersistsTheTimeCeiling() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = TimeCeilingViewModel(preferences)

        viewModel.state.test {
            viewModel.onValueChange(2)
            assertEquals(10, awaitMatching { it.value == 10 }.value)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(10, preferences.preferences.first().maxMinutes)
    }
}

class DietAllergiesViewModelTest : MainDispatcherTestCase() {

    @Test
    fun listsEveryPreferenceAndTogglesIt() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = DietAllergiesViewModel(preferences)

        viewModel.state.test {
            val initial = awaitMatching { it.options.isNotEmpty() }
            assertEquals(DietaryPreference.entries.size, initial.options.size)

            viewModel.onToggle(DietaryPreference.Vegan)
            val toggled = awaitMatching { state ->
                state.options.first { it.preference == DietaryPreference.Vegan }.selected
            }
            assertNotNull(toggled.options.first { it.preference == DietaryPreference.Vegan })
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(
            preferences.preferences.first().dietaryPreferences.contains(DietaryPreference.Vegan),
        )
    }
}

class HouseholdSizeViewModelTest : MainDispatcherTestCase() {

    @Test
    fun offersOneToSixAndPersistsTheChoice() = runTest(dispatcher) {
        val preferences = InMemoryPreferencesRepository()
        val viewModel = HouseholdSizeViewModel(preferences)

        viewModel.state.test {
            val initial = awaitMatching { it.sizes.isNotEmpty() }
            assertEquals(listOf(1, 2, 3, 4, 5, 6), initial.sizes)

            viewModel.onSelect(4)
            assertEquals(4, awaitMatching { it.selected == 4 }.selected)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(4, preferences.preferences.first().householdSize)
    }
}
