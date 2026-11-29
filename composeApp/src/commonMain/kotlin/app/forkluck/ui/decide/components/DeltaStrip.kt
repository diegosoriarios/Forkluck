package app.forkluck.ui.decide.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.TwoVariants

/**
 * The trade-off in one line, read from the faster card relative to the lighter one:
 * "+140 kcal · −10 min". Figures use tabular numerals so they align across pairs.
 */
@Composable
fun DeltaStrip(
    pair: TwoVariants,
    modifier: Modifier = Modifier,
) {
    val calories = pair.second.calories - pair.first.calories
    val minutes = pair.second.totalMinutes - pair.first.totalMinutes

    Text(
        text = "${signed(calories)} kcal · ${signed(minutes)} min",
        modifier = modifier,
        style = ForkluckTheme.typography.num,
        color = ForkluckTheme.colors.textSecondary,
        textAlign = TextAlign.Center,
    )
}

private fun signed(value: Int): String = when {
    value > 0 -> "+$value"
    value < 0 -> "−${-value}"
    else -> "0"
}
