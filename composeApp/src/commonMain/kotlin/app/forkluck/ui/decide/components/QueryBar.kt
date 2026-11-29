package app.forkluck.ui.decide.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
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
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * The pinned query bar: the product's single prompt. Typing and pressing search is the only way to
 * ask for a pair; the results replace the suggestion rows beneath it on the same screen.
 */
@Composable
fun QueryBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    submitEnabled: Boolean = true,
    placeholder: String = "What are you eating tonight?",
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.innerShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, shapes.innerShape)
            .heightIn(min = sizes.controlHeight)
            .padding(start = ForkluckTheme.spacing.x4, end = ForkluckTheme.spacing.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = placeholder },
            singleLine = true,
            textStyle = ForkluckTheme.typography.body.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.textPrimary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            style = ForkluckTheme.typography.body,
                            color = colors.textMuted,
                        )
                    }
                    innerTextField()
                }
            },
        )

        TextButton(
            onClick = onSubmit,
            enabled = submitEnabled && value.isNotBlank(),
            colors = ButtonDefaults.textButtonColors(
                contentColor = colors.textPrimary,
                disabledContentColor = colors.actionDisabledContent,
            ),
        ) {
            Text(
                text = "Show me two",
                style = ForkluckTheme.typography.button,
            )
        }
    }
}
