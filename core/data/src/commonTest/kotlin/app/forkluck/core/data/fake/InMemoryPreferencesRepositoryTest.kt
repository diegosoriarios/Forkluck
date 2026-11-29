package app.forkluck.core.data.fake

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InMemoryPreferencesRepositoryTest {

    @Test
    fun coercesValuesIntoTheDesignRanges() = runTest {
        val repository = InMemoryPreferencesRepository()

        repository.update {
            it.copy(maxCalories = 5_000, maxMinutes = 1, householdSize = 12)
        }

        val preferences = repository.preferences.first()
        assertEquals(900, preferences.maxCalories)
        assertEquals(10, preferences.maxMinutes)
        assertEquals(6, preferences.householdSize)
    }

    @Test
    fun marksOnboardingComplete() = runTest {
        val repository = InMemoryPreferencesRepository()

        repository.setOnboardingCompleted(true)

        assertTrue(repository.preferences.first().onboardingCompleted)
    }

    @Test
    fun updateIsVisibleToSubscribers() = runTest {
        val repository = InMemoryPreferencesRepository()
        val initial = repository.preferences.first()

        repository.update { it.copy(householdSize = 4) }

        val updated = repository.preferences.first()
        assertEquals(2, initial.householdSize)
        assertEquals(4, updated.householdSize)
    }
}
