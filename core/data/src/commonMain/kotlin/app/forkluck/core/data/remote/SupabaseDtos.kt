package app.forkluck.core.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire shape of the Supabase RPC `two_variants`. The backend is expected to return an array of
 * exactly two rows; the repository rejects anything else.
 */
@Serializable
internal data class SupabaseVariantDto(
    val id: String,
    @SerialName("recipe_id") val recipeId: String,
    @SerialName("recipe_name") val recipeName: String,
    val servings: Int = 2,
    val strategy: String,
    val calories: Int,
    @SerialName("total_minutes") val totalMinutes: Int,
    val difficulty: String,
    val differentiator: String = "",
    val rationale: String = "",
    @SerialName("photo_caption") val photoCaption: String? = null,
    val ingredients: List<SupabaseIngredientDto> = emptyList(),
    val steps: List<SupabaseStepDto> = emptyList(),
)

@Serializable
internal data class SupabaseIngredientDto(
    val name: String,
    val quantity: String,
    val note: String? = null,
)

@Serializable
internal data class SupabaseStepDto(
    val number: Int,
    val instruction: String,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
)
