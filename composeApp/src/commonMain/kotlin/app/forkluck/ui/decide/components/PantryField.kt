package app.forkluck.ui.decide.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import app.forkluck.core.designsystem.component.IngredientChip
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Optional fridge field: ingredient chips plus an add affordance. This is a field on Decide, never
 * a pantry screen. Selected-looking chips represent what is already in the kitchen and tap to
 * remove.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryField(
    items: List<String>,
    isEditorOpen: Boolean,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpen: () -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "anything in the fridge?",
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = ForkluckTheme.typography.meta,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.x2))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.x2),
            verticalArrangement = Arrangement.spacedBy(spacing.x2),
        ) {
            items.forEach { item ->
                IngredientChip(
                    label = item,
                    selected = true,
                    onClick = { onRemove(item) },
                )
            }
            IngredientChip(
                label = "+ Add",
                selected = false,
                onClick = onOpen,
            )
        }

        if (isEditorOpen) {
            Spacer(Modifier.height(spacing.x2))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.pillShape)
                    .background(colors.surfaceCard)
                    .border(sizes.borderWidth, colors.border, shapes.pillShape)
                    .padding(start = spacing.x4, end = spacing.x1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Add an ingredient" },
                    singleLine = true,
                    textStyle = ForkluckTheme.typography.card.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.textPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    decorationBox = { innerTextField ->
                        if (draft.isBlank()) {
                            Text(
                                text = "Add an ingredient",
                                style = ForkluckTheme.typography.card,
                                color = colors.textMuted,
                            )
                        }
                        innerTextField()
                    },
                )
                TextButton(onClick = onSubmit) {
                    Text(
                        text = "Add",
                        style = ForkluckTheme.typography.button,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}
