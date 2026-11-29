package app.forkluck.android.design

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.text.TextLayoutResult
import app.forkluck.core.designsystem.theme.ForkluckDecideTheme
import app.forkluck.core.model.Difficulty
import app.forkluck.core.model.Recipe
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.TwoVariants
import app.forkluck.core.model.VariantStrategy
import app.forkluck.ui.components.DecideResultCardTag
import app.forkluck.ui.components.RecipeCardNameTag
import app.forkluck.ui.decide.components.DecideResults
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The two-option parity rule as a test: both result cards must measure the same width, and their
 * names must use the identical type scale. No card may read as the recommended one.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class DecideParityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cardsHaveEqualWidth() {
        composeRule.setContent {
            ForkluckDecideTheme {
                DecideResults(
                    pair = samplePair(),
                    onOpenDetail = {},
                    onRegenerate = {},
                )
            }
        }

        val cards = composeRule.onAllNodesWithTag(DecideResultCardTag).fetchSemanticsNodes()
        assertEquals(2, cards.size, "the result state must render exactly two cards")
        val widthDelta = abs(cards[0].boundsInRoot.width - cards[1].boundsInRoot.width)
        assertTrue(widthDelta <= 0.5f, "both cards must measure the same width")
    }

    @Test
    fun cardsShareTheSameTypeScale() {
        composeRule.setContent {
            ForkluckDecideTheme {
                DecideResults(
                    pair = samplePair(),
                    onOpenDetail = {},
                    onRegenerate = {},
                )
            }
        }

        val names = composeRule
            .onAllNodesWithTag(RecipeCardNameTag, useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertEquals(2, names.size, "both cards must expose their name text")

        val first = names[0].textLayout().layoutInput.style
        val second = names[1].textLayout().layoutInput.style

        assertEquals(first.fontSize, second.fontSize, "card names must share one font size")
        assertEquals(first.fontWeight, second.fontWeight, "card names must share one weight")
        assertEquals(first.fontFamily, second.fontFamily, "card names must share one family")
        assertEquals(first.lineHeight, second.lineHeight, "card names must share one line height")
    }

    private fun SemanticsNode.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun samplePair(): TwoVariants {
        val recipe = Recipe(
            id = "recipe-lemon-chicken",
            name = "Lemon herb chicken",
            servings = 2,
            imageCaption = "Lemon herb chicken",
        )

        fun variant(
            id: String,
            calories: Int,
            minutes: Int,
            strategy: VariantStrategy,
        ) = RecipeVariant(
            id = id,
            recipe = recipe,
            strategy = strategy,
            calories = calories,
            totalMinutes = minutes,
            difficulty = Difficulty.Easy,
            ingredients = emptyList(),
            steps = emptyList(),
            differentiator = "grilled, no oil",
            rationale = "",
        )

        return TwoVariants(
            first = variant("lighter", 412, 32, VariantStrategy.FewerCalories),
            second = variant("faster", 604, 18, VariantStrategy.Faster),
        )
    }
}
