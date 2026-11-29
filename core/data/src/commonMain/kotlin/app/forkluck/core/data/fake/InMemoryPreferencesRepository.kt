package app.forkluck.core.data.fake

import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Process-local preferences. Survives while the app is alive; SQLDelight takes over when real
 * persistence lands.
 */
class InMemoryPreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : PreferencesRepository {

    private val state = MutableStateFlow(initial.coerced())

    override val preferences: Flow<UserPreferences> = state.asStateFlow()

    /** Current value for synchronous reads; mirrors [preferences]. */
    val current: StateFlow<UserPreferences> get() = state.asStateFlow()

    override suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        state.update { transform(it).coerced() }
    }
}
