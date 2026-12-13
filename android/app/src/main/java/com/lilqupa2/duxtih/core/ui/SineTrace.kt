package com.lilqupa2.duxtih.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SineTrace(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    amplitude: Dp = 14.dp,
    periods: Float = 2f,
    strokeWidth: Dp = 1.5.dp,
    glow: Boolean = true
) {
    Canvas(modifier = modifier) {
        val amplitudePx = amplitude.toPx()
        val centerY = size.height / 2f
        val path = Path()
        val steps = 72
        for (step in 0..steps) {
            val fraction = step / steps.toFloat()
            val x = fraction * size.width
            val angle = 2.0 * PI * (fraction * periods + progress)
            val y = centerY - amplitudePx * sin(angle).toFloat()
            if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        if (glow) {
            drawPath(
                path = path,
                color = color.copy(alpha = 0.22f),
                style = Stroke(width = strokeWidth.toPx() * 4f, cap = StrokeCap.Round)
            )
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
        val markerAngle = 2.0 * PI * (periods * 0.5f + progress)
        drawCircle(
            color = color,
            radius = strokeWidth.toPx() * 2f,
            center = Offset(size.width * 0.5f, centerY - amplitudePx * sin(markerAngle).toFloat())
        )
    }
}
