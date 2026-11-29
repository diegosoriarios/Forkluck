package app.forkluck.core.data.preferences

import app.forkluck.core.model.DietaryPreference
import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersistentPreferencesRepositoryTest {

    @Test
    fun startsFromDefaultsWhenNothingIsStored() = runTest {
        val repository = PersistentPreferencesRepository(InMemoryKeyValueStore())

        assertEquals(UserPreferences(), repository.preferences.first())
    }

    @Test
    fun answersSurviveANewRepositoryOverTheSameStore() = runTest {
        val store = InMemoryKeyValueStore()
        val first = PersistentPreferencesRepository(store)

        first.update {
            it.copy(
                onboardingCompleted = true,
                dietaryPreferences = setOf(DietaryPreference.Vegan),
                maxCalories = 480,
                maxMinutes = 25,
                householdSize = 4,
            )
        }

        val restored = PersistentPreferencesRepository(store).preferences.first()
        assertTrue(restored.onboardingCompleted)
        assertEquals(setOf(DietaryPreference.Vegan), restored.dietaryPreferences)
        assertEquals(480, restored.maxCalories)
        assertEquals(25, restored.maxMinutes)
        assertEquals(4, restored.householdSize)
    }

    @Test
    fun storedValuesAreCoercedIntoTheSupportedRanges() = runTest {
        val store = InMemoryKeyValueStore()
        PersistentPreferencesRepository(store).update {
            it.copy(maxCalories = 5_000, maxMinutes = 1, householdSize = 99)
        }

        val restored = PersistentPreferencesRepository(store).preferences.first()
        assertEquals(UserPreferences.CalorieRange.last, restored.maxCalories)
        assertEquals(UserPreferences.MinuteRange.first, restored.maxMinutes)
        assertEquals(UserPreferences.HouseholdRange.last, restored.householdSize)
    }

    @Test
    fun unreadableEntryFallsBackToDefaults() = runTest {
        val store = InMemoryKeyValueStore(mapOf("forkluck.userPreferences" to "{not json"))

        val restored = PersistentPreferencesRepository(store).preferences.first()
        assertFalse(restored.onboardingCompleted)
        assertEquals(UserPreferences.DefaultCalorieCeiling, restored.maxCalories)
    }
}
