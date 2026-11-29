package app.forkluck.core.data.remote

import app.forkluck.core.data.repository.RecipeRepository
import app.forkluck.core.data.repository.RecipeSearchFailure
import app.forkluck.core.data.repository.RecipeSearchResult
import app.forkluck.core.model.DietaryPreference
import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.TwoVariants
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

/**
 * Supabase-backed implementation of the pair endpoint:
 *
 * `GET {supabaseUrl}/rest/v1/rpc/two_variants?craving=…&max_calories=…&max_minutes=…`
 *
 * The anon key is sent as both `apikey` and a bearer token, which is how Supabase secures REST
 * calls. The response is an array of variant rows; anything other than exactly two distinct rows is
 * a failure, never a one-card screen.
 */
class RemoteRecipeRepository(
    private val client: HttpClient,
    private val baseUrl: String,
    private val anonKey: String,
    private val endpointPath: String = "/rest/v1/rpc/two_variants",
    private val variantsPath: String = "/rest/v1/recipe_variants",
) : RecipeRepository {

    override suspend fun twoVariants(request: RecipeRequest): RecipeSearchResult {
        val normalized = request.normalized()
        if (normalized.isEmptyCraving) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.InvalidRequest)
        }

        val response = try {
            client.get(baseUrl.trimEnd('/') + endpointPath) {
                header("apikey", anonKey)
                bearerAuth(anonKey)
                parameter("craving", normalized.craving)
                parameter("household_size", normalized.householdSize)
                normalized.maxCalories?.let { parameter("max_calories", it) }
                normalized.maxMinutes?.let { parameter("max_minutes", it) }
                if (normalized.pantry.isNotEmpty()) {
                    parameter("pantry", normalized.pantry.joinToString(","))
                }
                if (normalized.excludedVariantIds.isNotEmpty()) {
                    parameter("exclude", normalized.excludedVariantIds.joinToString(","))
                }
                if (normalized.dietaryPreferences.isNotEmpty()) {
                    parameter(
                        "diets",
                        normalized.dietaryPreferences.joinToString(",") { it.wireValue() },
                    )
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.Network)
        }

        if (!response.status.isSuccess()) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.Server)
        }

        val rows = try {
            response.body<List<SupabaseVariantDto>>()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return RecipeSearchResult.Failed(RecipeSearchFailure.Malformed)
        }

        return rows.toSearchResult()
    }

    override suspend fun variant(variantId: String): RecipeVariant? {
        if (variantId.isBlank()) return null

        val response = try {
            client.get(baseUrl.trimEnd('/') + variantsPath) {
                header("apikey", anonKey)
                bearerAuth(anonKey)
                parameter("id", "eq.$variantId")
                parameter("limit", 1)
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return null
        }

        if (!response.status.isSuccess()) return null

        val rows = try {
            response.body<List<SupabaseVariantDto>>()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return null
        }

        return rows.firstOrNull()?.toModel()
    }
}

internal fun List<SupabaseVariantDto>.toSearchResult(): RecipeSearchResult {
    if (size != 2) return RecipeSearchResult.Failed(RecipeSearchFailure.NoVariants)

    val first = this[0].toModel() ?: return RecipeSearchResult.Failed(RecipeSearchFailure.Malformed)
    val second = this[1].toModel() ?: return RecipeSearchResult.Failed(RecipeSearchFailure.Malformed)
    if (first.id == second.id) return RecipeSearchResult.Failed(RecipeSearchFailure.NoVariants)

    return RecipeSearchResult.Two(TwoVariants(first = first, second = second))
}

private fun DietaryPreference.wireValue(): String = when (this) {
    DietaryPreference.Vegetarian -> "vegetarian"
    DietaryPreference.Vegan -> "vegan"
    DietaryPreference.Pescatarian -> "pescatarian"
    DietaryPreference.GlutenFree -> "gluten_free"
    DietaryPreference.DairyFree -> "dairy_free"
    DietaryPreference.NutFree -> "nut_free"
}
