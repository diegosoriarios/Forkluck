package app.forkluck.android.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.forkluck.core.designsystem.component.HairlineDivider
import app.forkluck.core.designsystem.component.ImageWell
import app.forkluck.core.designsystem.component.IngredientChip
import app.forkluck.core.designsystem.component.MetricPill
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.component.SecondaryButton
import app.forkluck.core.designsystem.theme.ForkluckCookTheme
import app.forkluck.core.designsystem.theme.ForkluckDecideTheme
import app.forkluck.core.designsystem.theme.ForkluckDetailTheme
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.designsystem.token.ForkluckMode
import app.forkluck.core.designsystem.token.ForkluckPalette

/**
 * Debug-only parity surface: every base component rendered in all three modes, on its own ground.
 * Nothing here is compiled into release builds (it lives in `src/debug`).
 */
@Composable
fun DesignSystemScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForkluckPalette.SurfaceDecide)
            .verticalScroll(rememberScrollState()),
    ) {
        ForkluckMode.entries.forEach { mode ->
            DesignSystemModeSection(
                mode = mode,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * One mode, fully themed. Split out so screenshot tests can render a single mode in isolation.
 */
@Composable
fun DesignSystemModeSection(
    mode: ForkluckMode,
    modifier: Modifier = Modifier,
) {
    when (mode) {
        ForkluckMode.Decide -> ForkluckDecideTheme { ModeContent(mode, modifier) }
        ForkluckMode.Detail -> ForkluckDetailTheme { ModeContent(mode, modifier) }
        ForkluckMode.Cook -> ForkluckCookTheme { ModeContent(mode, modifier) }
    }
}

@Composable
private fun ModeContent(
    mode: ForkluckMode,
    modifier: Modifier,
) {
    val label = when (mode) {
        ForkluckMode.Decide -> "Decide"
        ForkluckMode.Detail -> "Detail"
        ForkluckMode.Cook -> "Cook"
    }

    ScreenScaffold(modifier = modifier, scrollable = false, fillHeight = false) {
        Text(
            text = "$label mode",
            style = ForkluckTheme.typography.display,
            color = ForkluckTheme.colors.textPrimary,
        )
        Text(
            text = "Surface · text · hairline · actions · metrics · chips",
            modifier = Modifier.padding(top = ForkluckTheme.spacing.x1),
            style = ForkluckTheme.typography.meta,
            color = ForkluckTheme.colors.textSecondary,
        )

        SectionLabel("Type scale")
        Text(
            text = "Serif display",
            style = ForkluckTheme.typography.display,
            color = ForkluckTheme.colors.textPrimary,
        )
        Text(
            text = "Serif recipe name",
            style = ForkluckTheme.typography.title,
            color = ForkluckTheme.colors.textPrimary,
        )
        Text(
            text = "Inter body copy for all functional text.",
            style = ForkluckTheme.typography.body,
            color = ForkluckTheme.colors.textPrimary,
        )

        SectionLabel("Actions")
        Buttons()

        SectionLabel("Metrics — tabular numerals")
        Metrics()

        SectionLabel("Hairline")
        HairlineDivider()

        SectionLabel("Image well")
        ImageWell(caption = "Recipe photo")

        SectionLabel("Ingredient chips")
        Chips()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Buttons() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2),
        verticalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2),
    ) {
        PrimaryButton(text = "Show me two", onClick = {})
        PrimaryButton(text = "Disabled", onClick = {}, enabled = false)
        SecondaryButton(text = "Settings", onClick = {})
        SecondaryButton(text = "Disabled", onClick = {}, enabled = false)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Metrics() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2)) {
        MetricPill(value = "612", label = "kcal")
        MetricPill(value = "24", label = "min")
        MetricPill(value = "2", label = "servings")
        MetricPill(value = "1,140", label = "kcal")
        MetricPill(value = "8", label = "min")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x2),
        verticalArrangement = Arrangement.spacedBy(ForkluckTheme.spacing.x1),
    ) {
        IngredientChip(label = "Chicken", selected = false, onClick = {})
        IngredientChip(label = "Chilli", selected = true, onClick = {})
        IngredientChip(label = "Lime", selected = false, onClick = {})
        IngredientChip(label = "Coriander", selected = false, onClick = {}, enabled = false)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Spacer(Modifier.height(ForkluckTheme.spacing.x6))
    Text(
        text = text.uppercase(),
        style = ForkluckTheme.typography.section,
        color = ForkluckTheme.colors.textSecondary,
    )
    Spacer(Modifier.height(ForkluckTheme.spacing.x2))
}
