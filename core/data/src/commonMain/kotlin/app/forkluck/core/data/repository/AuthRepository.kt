package app.forkluck.core.data.repository

import app.forkluck.core.model.AuthSession
import kotlinx.coroutines.flow.Flow

/**
 * Session boundary. The MVP only needs an anonymous identity, but the interface already matches the
 * Supabase auth shape so the real implementation can drop in later.
 */
interface AuthRepository {

    val session: Flow<AuthSession?>

    suspend fun signInAnonymously(): AuthSession

    suspend fun signOut()
}
