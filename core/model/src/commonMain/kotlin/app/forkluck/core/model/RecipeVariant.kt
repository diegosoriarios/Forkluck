package app.forkluck.core.model

/**
 * A rendition of a [Recipe] optimised for one axis. A search's pair normally contains one
 * [VariantStrategy.FewerCalories] and one [VariantStrategy.Faster] variant.
 */
enum class VariantStrategy {
    FewerCalories,
    Faster,
}

enum class Difficulty {
    Easy,
    Medium,
    Hard,
}

/**
 * Everything a card, a detail frame and cook mode need, in one immutable payload.
 *
 * [differentiator] is the one-line card copy ("grilled, no oil"); [rationale] is the expanded
 * "why this one" paragraph.
 */
data class RecipeVariant(
    val id: String,
    val recipe: Recipe,
    val strategy: VariantStrategy,
    val calories: Int,
    val totalMinutes: Int,
    val difficulty: Difficulty,
    val ingredients: List<Ingredient>,
    val steps: List<Step>,
    val differentiator: String,
    val rationale: String,
)

/**
 * The exactly-two rule, encoded in the type. There is no list, no null, no "empty" state: a search
 * either produces this value or fails, so no caller can render one card or three.
 *
 * [first] and [second] are positions, not recommendations. DESIGN.md requires both cards to carry
 * identical visual weight.
 */
data class TwoVariants(
    val first: RecipeVariant,
    val second: RecipeVariant,
) {
    val all: List<RecipeVariant> get() = listOf(first, second)

    val asPair: Pair<RecipeVariant, RecipeVariant> get() = first to second

    fun <T> map(transform: (RecipeVariant) -> T): Pair<T, T> =
        transform(first) to transform(second)

    /** First minus second; the UI decides which side reads as "+". */
    val calorieDelta: Int get() = first.calories - second.calories

    /** First minus second, in minutes. */
    val minuteDelta: Int get() = first.totalMinutes - second.totalMinutes

    companion object {
        /** Stable layout order: the lower-calorie variant always lands in [first]. */
        fun ordered(
            a: RecipeVariant,
            b: RecipeVariant,
        ): TwoVariants = if (a.calories <= b.calories) TwoVariants(a, b) else TwoVariants(b, a)
    }
}
