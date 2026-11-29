package com.upchiapas.kt_demohilt.ui.components.progress

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upchiapas.kt_demohilt.core.ui.formatSteps
import com.upchiapas.kt_demohilt.ui.theme.AmberGold
import com.upchiapas.kt_demohilt.ui.theme.CoralSunset
import com.upchiapas.kt_demohilt.ui.theme.PastelLime
import com.upchiapas.kt_demohilt.ui.theme.TabularNumbers

/** Anillo de progreso diario del Dashboard ("8,420 · Meta: 10,000"). Anima en 600 ms. */
@Composable
fun StepsRing(
    steps: Int,
    goal: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 16.dp,
) {
    val progress by animateFloatAsState(
        targetValue = if (goal > 0) (steps.toFloat() / goal).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(600, delayMillis = 50, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "stepsRing",
    )
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arc = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(track, -90f, 360f, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            rotate(-90f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(PastelLime, AmberGold, CoralSunset)),
                    startAngle = 0f, sweepAngle = 360f * progress, useCenter = false,
                    topLeft = topLeft, size = arc, style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Text(
                formatSteps(steps),
                style = MaterialTheme.typography.displayLarge.merge(TabularNumbers),
            )
            Text(
                "Meta: ${formatSteps(goal)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
