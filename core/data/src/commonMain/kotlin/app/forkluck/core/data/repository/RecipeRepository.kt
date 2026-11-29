package app.forkluck.core.data.repository

import app.forkluck.core.model.RecipeRequest
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.TwoVariants

/**
 * The only way the UI obtains recipes. The success type is [TwoVariants], so an implementation can
 * never hand back one card or three.
 */
interface RecipeRepository {
    suspend fun twoVariants(request: RecipeRequest): RecipeSearchResult

    /**
     * Looks up one variant by id for the detail destination. Null covers both "not found" and
     * "could not be fetched"; detail treats it as a retryable miss.
     */
    suspend fun variant(variantId: String): RecipeVariant?
}

sealed interface RecipeSearchResult {

    data class Two(val variants: TwoVariants) : RecipeSearchResult

    data class Failed(val reason: RecipeSearchFailure) : RecipeSearchResult
}

enum class RecipeSearchFailure {
    /** The request never reached the backend (offline, timeout, DNS). */
    Network,

    /** The backend answered with a non-2xx status. */
    Server,

    /** The request was not usable (for example a blank craving). */
    InvalidRequest,

    /** The backend returned fewer or more than two variants. */
    NoVariants,

    /** The payload could not be interpreted. */
    Malformed,

    Unknown,
}

fun RecipeSearchResult.variantsOrNull(): TwoVariants? =
    (this as? RecipeSearchResult.Two)?.variants

fun RecipeSearchResult.failureOrNull(): RecipeSearchFailure? =
    (this as? RecipeSearchResult.Failed)?.reason
