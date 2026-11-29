package app.forkluck.core.data.repository

import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Persisted onboarding answers. Later phases swap the in-memory store for SQLDelight behind this
 * interface; nothing above the data layer needs to change.
 */
interface PreferencesRepository {

    val preferences: Flow<UserPreferences>

    suspend fun update(transform: (UserPreferences) -> UserPreferences)

    suspend fun setOnboardingCompleted(completed: Boolean) {
        update { it.copy(onboardingCompleted = completed) }
    }
}
