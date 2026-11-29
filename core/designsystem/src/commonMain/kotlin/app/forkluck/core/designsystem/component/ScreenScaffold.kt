package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Mode-aware screen ground: paints the current mode's surface, respects safe areas and the app
 * gutter, and scrolls by default. Screens never paint their own background.
 */
@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    fillHeight: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    Column(
        modifier = modifier
            .then(if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .background(colors.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = spacing.gutter, vertical = spacing.x4),
        content = content,
    )
}
