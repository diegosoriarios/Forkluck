package app.forkluck.ui.cook.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.ui.cook.StepTimerUi

/**
 * Timer pill for a step that declares a duration: tabular countdown inside a 0.5px progress ring,
 * on `--surface-cook-raised`. Tapping starts, pauses, or restarts.
 */
@Composable
fun TimerPill(
    timer: StepTimerUi,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing

    val time = formatTime(timer.remainingSeconds)
    val label = when {
        timer.isFinished -> "Done"
        timer.isRunning -> "Running"
        else -> "Timer"
    }
    val description = if (timer.isFinished) "Timer finished" else "Timer, $time remaining"

    Row(
        modifier = modifier
            .clip(shapes.pillShape)
            .background(colors.surfaceRaised)
            .border(sizes.borderWidth, colors.border, shapes.pillShape)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { contentDescription = description }
            .padding(horizontal = spacing.x3, vertical = spacing.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimerRing(progress = timer.progress, time = time)
        Spacer(Modifier.width(spacing.x3))
        Text(
            text = label,
            style = ForkluckTheme.typography.meta,
            color = colors.textMuted,
        )
    }
}

@Composable
private fun TimerRing(
    progress: Float,
    time: String,
) {
    val colors = ForkluckTheme.colors
    val sizes = ForkluckTheme.sizes

    Box(
        modifier = Modifier.size(sizes.timerRingSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = sizes.timerRingStroke.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

            drawArc(
                color = colors.border,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            drawArc(
                color = colors.textPrimary,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
        }

        Text(
            text = time,
            style = ForkluckTheme.typography.num,
            color = colors.textPrimary,
        )
    }
}

private fun formatTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
