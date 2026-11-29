package app.forkluck.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme

/**
 * Onboarding progress: five 6px dots, the current one filled with the ink, the rest hairline.
 * DESIGN.md explicitly rejects a chunky bar here.
 */
@Composable
fun ProgressDots(
    current: Int,
    modifier: Modifier = Modifier,
    total: Int = 5,
) {
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing
    val dotSize = ForkluckTheme.sizes.progressDotSize
    val description = "Step ${current + 1} of $total"

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(spacing.x2),
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (index == current) colors.textPrimary else colors.border),
            )
        }
    }
}
