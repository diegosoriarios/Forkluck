package app.forkluck.core.data.di

import app.forkluck.core.data.config.ApiConfig
import app.forkluck.core.data.fake.InMemoryAuthRepository
import app.forkluck.core.data.fake.InMemoryPreferencesRepository
import app.forkluck.core.data.fake.InMemoryRecipeRepository
import app.forkluck.core.data.preferences.KeyValueStore
import app.forkluck.core.data.preferences.PersistentPreferencesRepository
import app.forkluck.core.data.remote.RemoteRecipeRepository
import app.forkluck.core.data.remote.createRecipeHttpClient
import app.forkluck.core.data.repository.AuthRepository
import app.forkluck.core.data.repository.PreferencesRepository
import app.forkluck.core.data.repository.RecipeRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The data layer's single Koin module. One module per layer, as the architecture requires.
 *
 * The remote repository only activates when the feature flag is on *and* credentials exist; a
 * misconfigured build silently keeps the offline catalog instead of failing.
 */
fun dataModule(
    config: ApiConfig,
    preferencesStore: KeyValueStore? = null,
): Module = module {

    single { config }

    single<RecipeRepository> {
        if (config.remoteRecipesEnabled) {
            RemoteRecipeRepository(
                client = createRecipeHttpClient(),
                baseUrl = config.supabaseUrl,
                anonKey = config.supabaseAnonKey,
            )
        } else {
            InMemoryRecipeRepository()
        }
    }

    single<PreferencesRepository> {
        preferencesStore
            ?.let { store -> PersistentPreferencesRepository(store) }
            ?: InMemoryPreferencesRepository()
    }

    single<AuthRepository> { InMemoryAuthRepository() }
}
