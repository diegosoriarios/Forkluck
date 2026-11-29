package app.forkluck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.component.ImageWell
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.VariantStrategy

/**
 * The single recipe card, used by the onboarding reveal and the Decide results. Both cards in a
 * pair share this component and therefore identical weight: same radius, padding, type scale and
 * information density, with no "recommended" treatment.
 */
@Composable
fun RecipeVariantCard(
    variant: RecipeVariant,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val cardShape = shapes.cardShape
    val tag = when (variant.strategy) {
        VariantStrategy.FewerCalories -> "LOW CAL"
        VariantStrategy.Faster -> "QUICK"
    }

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, cardShape)
            .then(
                if (onClick != null) {
                    Modifier
                        .clickable(role = Role.Button, onClick = onClick)
                        .semantics(mergeDescendants = true) { }
                } else {
                    Modifier
                },
            )
            .padding(spacing.x3),
    ) {
        ImageWell(caption = variant.recipe.imageCaption)

        Spacer(Modifier.height(spacing.x3))
        Text(
            text = tag,
            style = ForkluckTheme.typography.meta,
            color = colors.textMuted,
        )

        Spacer(Modifier.height(spacing.x1))
        Text(
            text = variant.recipe.name,
            style = ForkluckTheme.typography.card,
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag(RecipeCardNameTag),
        )

        Spacer(Modifier.height(spacing.x2))
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.x1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = variant.calories.toString(),
                style = ForkluckTheme.typography.num,
                color = colors.textPrimary,
            )
            Text(
                text = "kcal",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
            Text(
                text = "·",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
            Text(
                text = variant.totalMinutes.toString(),
                style = ForkluckTheme.typography.num,
                color = colors.textPrimary,
            )
            Text(
                text = "min",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
        }

        Spacer(Modifier.height(spacing.x2))
        HairlineDivider()
        Spacer(Modifier.height(spacing.x2))
        Text(
            text = variant.differentiator,
            style = ForkluckTheme.typography.meta,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
