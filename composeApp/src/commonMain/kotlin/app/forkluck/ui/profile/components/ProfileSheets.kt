package app.forkluck.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.component.IngredientChip
import app.forkluck.core.designsystem.component.ModalScrim
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.component.SegmentedControl
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.model.DietaryPreference
import app.forkluck.ui.common.label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietPreferencesSheet(
    selected: Set<DietaryPreference>,
    onToggle: (DietaryPreference) -> Unit,
    onDone: () -> Unit,
) {
    SettingsSheet(title = "DIETARY PREFERENCES", onDone = onDone) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2),
            verticalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2),
        ) {
            DietaryPreference.entries.forEach { preference ->
                IngredientChip(
                    label = preference.label(),
                    selected = preference in selected,
                    onClick = { onToggle(preference) },
                )
            }
        }
    }
}

@Composable
fun HouseholdSheet(
    selected: Int,
    options: List<Int>,
    onSelect: (Int) -> Unit,
    onDone: () -> Unit,
) {
    SettingsSheet(title = "HOUSEHOLD SIZE", onDone = onDone) {
        Text(
            text = "Portions scale to this.",
            style = ForkluckTheme.typography.body,
            color = ForkluckTheme.colors.textSecondary,
        )
        Spacer(Modifier.height(ForkluckTheme.spacing.x4))
        SegmentedControl(
            labels = options.map { it.toString() },
            selectedIndex = options.indexOf(selected).coerceAtLeast(0),
            onSelect = { index -> onSelect(options[index]) },
        )
    }
}

@Composable
fun CalorieCeilingSheet(
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    onDone: () -> Unit,
) {
    CeilingSheet(
        title = "CALORIE CEILING",
        value = value,
        unit = "kcal",
        range = range,
        onChange = onChange,
        onDone = onDone,
    )
}

@Composable
fun TimeCeilingSheet(
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    onDone: () -> Unit,
) {
    CeilingSheet(
        title = "TIME CEILING",
        value = value,
        unit = "min",
        range = range,
        onChange = onChange,
        onDone = onDone,
    )
}

@Composable
private fun CeilingSheet(
    title: String,
    value: Int,
    unit: String,
    range: IntRange,
    onChange: (Int) -> Unit,
    onDone: () -> Unit,
) {
    val colors = ForkluckTheme.colors

    SettingsSheet(title = title, onDone = onDone) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value.toString(),
                style = ForkluckTheme.typography.value,
                color = colors.textPrimary,
            )
            Text(
                text = " $unit",
                style = ForkluckTheme.typography.meta,
                color = colors.textMuted,
            )
        }

        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = colors.textPrimary,
                activeTrackColor = colors.textPrimary,
                inactiveTrackColor = colors.border,
            ),
        )
    }
}

@Composable
fun SignOutConfirmation(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val spacing = ForkluckTheme.spacing

    Box(modifier = Modifier.fillMaxSize()) {
        ModalScrim(onDismiss = onCancel)

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = spacing.gutter)
                .clip(shapes.cardShape)
                .background(colors.surfaceCard)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = "Sign out" }
                .padding(spacing.x6),
        ) {
            Text(
                text = "Sign out?",
                style = ForkluckTheme.typography.title,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = "Your onboarding answers stay on this device.",
                style = ForkluckTheme.typography.body,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.x6))
            PrimaryButton(
                text = "Sign out",
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(spacing.x2))
            SecondaryButton(
                text = "Cancel",
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SettingsSheet(
    title: String,
    onDone: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val spacing = ForkluckTheme.spacing

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        ModalScrim(onDismiss = onDone)

        val sheetShape = RoundedCornerShape(topStart = shapes.screen, topEnd = shapes.screen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = maxHeight * 0.86f)
                .clip(sheetShape)
                .background(colors.surfaceCard)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = title },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.gutter)
                    .padding(top = spacing.x3, bottom = spacing.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = ForkluckTheme.typography.section,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onDone,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.gutter)
                    .padding(bottom = spacing.x4),
            ) {
                content()
            }
        }
    }
}
