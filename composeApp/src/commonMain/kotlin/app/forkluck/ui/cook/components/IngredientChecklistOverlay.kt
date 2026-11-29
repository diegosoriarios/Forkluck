package app.forkluck.ui.cook.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.component.ModalScrim
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.Ingredient

/**
 * Ingredients checklist over the step view. Rows tick off in place; the scrim dismisses, and the
 * panel swallows taps so a stray tap does not close it.
 */
@Composable
fun IngredientChecklistOverlay(
    ingredients: List<Ingredient>,
    checked: Set<String>,
    onToggle: (String) -> Unit,
    onClose: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Box(modifier = Modifier.fillMaxSize()) {
        ModalScrim(onDismiss = onClose)

        val panelShape = RoundedCornerShape(topStart = shapes.screen, topEnd = shapes.screen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
                .clip(panelShape)
                .background(colors.surfaceRaised)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = "Ingredients" }
                .padding(spacing.gutter),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "INGREDIENTS",
                    style = ForkluckTheme.typography.section,
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onClose,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.textPrimary),
                ) {
                    Text(
                        text = "Done",
                        style = ForkluckTheme.typography.button,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                ingredients.forEachIndexed { index, ingredient ->
                    val isChecked = ingredient.name in checked
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = isChecked,
                                role = Role.Checkbox,
                                onValueChange = { onToggle(ingredient.name) },
                            )
                            .semantics(mergeDescendants = true) { }
                            .heightIn(min = sizes.minTouchTarget)
                            .padding(vertical = spacing.x2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isChecked) "✓" else "○",
                            style = ForkluckTheme.typography.button,
                            color = if (isChecked) colors.textPrimary else colors.textMuted,
                        )
                        Spacer(Modifier.width(spacing.x3))
                        Text(
                            text = ingredient.name,
                            style = ForkluckTheme.typography.body,
                            color = if (isChecked) colors.textMuted else colors.textPrimary,
                            textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = ingredient.quantity,
                            style = ForkluckTheme.typography.meta,
                            color = colors.textMuted,
                        )
                    }
                    if (index != ingredients.lastIndex) {
                        HairlineDivider(color = colors.border)
                    }
                }
            }
        }
    }
}
