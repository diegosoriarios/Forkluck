package app.forkluck.ui.detail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.component.SheetPrimaryButton
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.Ingredient
import app.forkluck.core.model.RecipeVariant
import app.forkluck.core.model.Step

/**
 * The cream sheet in its two frames. Collapsed shows the top of the ingredient list; expanded adds
 * the "why this one" reasoning, the numbered method and the Start cooking action.
 */
@Composable
fun ColumnScope.DetailSheet(
    variant: RecipeVariant,
    expanded: Boolean,
    onToggle: () -> Unit,
    onStartCooking: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.x3, bottom = spacing.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "INGREDIENTS & METHOD",
            style = ForkluckTheme.typography.section,
            color = colors.sheetTextMuted,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onToggle,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.sheetTextPrimary),
        ) {
            Text(
                text = if (expanded) "Close" else "Open",
                style = ForkluckTheme.typography.button,
            )
        }
    }

    if (expanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.gutter),
        ) {
            variant.ingredients.forEachIndexed { index, ingredient ->
                IngredientRow(ingredient)
                if (index != variant.ingredients.lastIndex) {
                    HairlineDivider(color = colors.sheetBorder)
                }
            }

            Spacer(Modifier.height(spacing.x6))
            SheetSectionLabel("WHY THIS ONE")
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = variant.rationale,
                style = ForkluckTheme.typography.body,
                color = colors.sheetTextPrimary,
            )
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = variant.differentiator,
                style = ForkluckTheme.typography.meta,
                color = colors.sheetTextMuted,
            )

            Spacer(Modifier.height(spacing.x6))
            SheetSectionLabel("METHOD")
            Spacer(Modifier.height(spacing.x2))
            variant.steps.forEach { step -> StepRow(step) }

            Spacer(Modifier.height(spacing.x6))
            SheetPrimaryButton(
                text = "Start cooking",
                onClick = onStartCooking,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(spacing.x6))
        }
    } else {
        val preview = variant.ingredients.take(2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.gutter),
        ) {
            preview.forEachIndexed { index, ingredient ->
                IngredientRow(ingredient)
                if (index != preview.lastIndex) {
                    HairlineDivider(color = colors.sheetBorder)
                }
            }
        }
    }
}

@Composable
private fun IngredientRow(ingredient: Ingredient) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.x3),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ingredient.name,
                style = ForkluckTheme.typography.body,
                color = colors.sheetTextPrimary,
            )
            ingredient.note?.let { note ->
                Spacer(Modifier.height(spacing.x1))
                Text(
                    text = note,
                    style = ForkluckTheme.typography.meta,
                    color = colors.sheetTextMuted,
                )
            }
        }

        Spacer(Modifier.width(spacing.x3))

        Text(
            text = ingredient.quantity,
            style = ForkluckTheme.typography.body,
            color = colors.sheetTextMuted,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun StepRow(step: Step) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.x2),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = step.number.toString(),
            style = ForkluckTheme.typography.num,
            color = colors.sheetTextMuted,
        )
        Spacer(Modifier.width(spacing.x3))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.instruction,
                style = ForkluckTheme.typography.body,
                color = colors.sheetTextPrimary,
            )
            step.durationMinutes?.let { minutes ->
                Spacer(Modifier.height(spacing.x1))
                Text(
                    text = "$minutes min",
                    style = ForkluckTheme.typography.meta,
                    color = colors.sheetTextMuted,
                )
            }
        }
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = ForkluckTheme.typography.section,
        color = ForkluckTheme.colors.sheetTextMuted,
    )
}
