package app.forkluck.ui.decide.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import app.forkluck.core.designsystem.component.RegenerationButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.TwoVariants
import app.forkluck.ui.components.DecideResultCardTag
import app.forkluck.ui.components.RecipeVariantCard

/**
 * The results half of Decide: serif pair header, the two equal cards at `--card-gap`, the delta
 * strip, and the single gradient regeneration pill. Split out so parity can be measured directly.
 */
@Composable
fun DecideResults(
    pair: TwoVariants,
    onOpenDetail: (String) -> Unit,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Column(modifier = modifier) {
        Text(
            text = "lighter or faster",
            style = ForkluckTheme.typography.title,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.x4))

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.cardGap)) {
            RecipeVariantCard(
                variant = pair.first,
                modifier = Modifier
                    .weight(1f)
                    .testTag(DecideResultCardTag),
                onClick = { onOpenDetail(pair.first.id) },
            )
            RecipeVariantCard(
                variant = pair.second,
                modifier = Modifier
                    .weight(1f)
                    .testTag(DecideResultCardTag),
                onClick = { onOpenDetail(pair.second.id) },
            )
        }

        Spacer(Modifier.height(spacing.x3))
        DeltaStrip(
            pair = pair,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(spacing.x6))
        RegenerationButton(
            text = "Show me two more",
            onClick = onRegenerate,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
