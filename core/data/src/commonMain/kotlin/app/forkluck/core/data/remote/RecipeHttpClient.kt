package app.forkluck.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal val ForkluckJson: Json = Json {
    ignoreUnknownKeys = true
}

/**
 * Shared client configuration. The engine itself is supplied by the platform artifacts
 * (`ktor-client-okhttp` on Android, `ktor-client-darwin` on iOS), which Ktor discovers at runtime.
 */
internal fun createRecipeHttpClient(): HttpClient = HttpClient {
    expectSuccess = false
    install(ContentNegotiation) {
        json(ForkluckJson)
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
        connectTimeoutMillis = 10_000
        socketTimeoutMillis = 15_000
    }
}
