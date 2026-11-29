package app.forkluck.core.data.fake

import app.forkluck.core.data.repository.AuthRepository
import app.forkluck.core.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local anonymous identity. No network, no account: DESIGN.md reveals the first pair before any
 * account is requested.
 */
class InMemoryAuthRepository : AuthRepository {

    private val state = MutableStateFlow<AuthSession?>(null)

    override val session: Flow<AuthSession?> = state.asStateFlow()

    override suspend fun signInAnonymously(): AuthSession {
        val session = AuthSession(
            userId = "local-anonymous",
            accessToken = null,
            isAnonymous = true,
        )
        state.value = session
        return session
    }

    override suspend fun signOut() {
        state.value = null
    }
}
