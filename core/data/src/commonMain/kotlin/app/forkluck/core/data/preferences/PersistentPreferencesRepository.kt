package app.forkluck.core.data.preferences

import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Preferences backed by a [KeyValueStore]. Values are encoded as JSON and written on every change,
 * so onboarding answers survive process death and the questionnaire is only shown once. A missing
 * or unreadable entry falls back to a fresh [UserPreferences] instead of failing at launch.
 */
class PersistentPreferencesRepository(
    private val store: KeyValueStore,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
) : PreferencesRepository {

    private val state = MutableStateFlow(load())

    override val preferences: Flow<UserPreferences> = state.asStateFlow()

    override suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        state.update { current ->
            val next = transform(current).coerced()
            store.putString(PreferencesKey, json.encodeToString(next))
            next
        }
    }

    private fun load(): UserPreferences {
        val raw = store.getString(PreferencesKey) ?: return UserPreferences()
        return runCatching { json.decodeFromString<UserPreferences>(raw) }
            .getOrDefault(UserPreferences())
            .coerced()
    }

    private companion object {
        const val PreferencesKey = "forkluck.userPreferences"
    }
}
