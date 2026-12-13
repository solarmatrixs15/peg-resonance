package com.lilqupa2.duxtih.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.MonoCaption
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun angleFromCenter(x: Float, y: Float, centerX: Float, centerY: Float): Float {
    val raw = atan2(x - centerX, centerY - y) * 180f / PI.toFloat()
    return if (raw < 0f) raw + 360f else raw
}

private fun snapDegrees(value: Float, step: Int): Int {
    val safeStep = if (step < 1) 1 else step
    val snapped = (value / safeStep).roundToInt() * safeStep
    return ((snapped % 360) + 360) % 360
}

@Composable
fun PhaseDial(
    phaseDeg: Int,
    snapStep: Int,
    locked: Boolean,
    readout: String,
    stateLabel: String,
    onPhaseChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp = 112.dp,
    interactive: Boolean = true
) {
    val needleAngle by animateFloatAsState(
        targetValue = phaseDeg.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f),
        label = "phaseNeedle"
    )
    val ringColor by animateColorAsState(
        targetValue = if (locked) TextMuted else AccentCyan,
        animationSpec = tween(260),
        label = "phaseRing"
    )
    val enabled = interactive && !locked
    val gestureModifier = if (enabled) {
        Modifier
            .pointerInput(snapStep) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val degrees = angleFromCenter(
                        change.position.x,
                        change.position.y,
                        size.width / 2f,
                        size.height / 2f
                    )
                    onPhaseChange(snapDegrees(degrees, snapStep))
                }
            }
            .pointerInput(snapStep) {
                detectTapGestures { position ->
                    val degrees = angleFromCenter(
                        position.x,
                        position.y,
                        size.width / 2f,
                        size.height / 2f
                    )
                    onPhaseChange(snapDegrees(degrees, snapStep))
                }
            }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(dialSize)
            .then(gestureModifier)
            .semantics { stateDescription = stateLabel },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(dialSize * 0.52f)
                .alpha(if (locked) 0.35f else 0.8f)
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 2.dp.toPx()
            drawCircle(
                color = ringColor.copy(alpha = 0.55f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            for (mark in 0 until GameConfig.OSC_PERIOD_TICKS) {
                val angle = (mark.toFloat() / GameConfig.OSC_PERIOD_TICKS) * 2f * PI.toFloat() - PI.toFloat() / 2f
                val major = mark % 6 == 0
                val inner = radius - if (major) 9.dp.toPx() else 5.dp.toPx()
                drawLine(
                    color = ringColor.copy(alpha = if (major) 0.85f else 0.35f),
                    start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                    end = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius),
                    strokeWidth = if (major) 2f else 1f
                )
            }
            val needleRadians = needleAngle * PI.toFloat() / 180f - PI.toFloat() / 2f
            val tip = Offset(
                center.x + cos(needleRadians) * (radius - 6.dp.toPx()),
                center.y + sin(needleRadians) * (radius - 6.dp.toPx())
            )
            drawLine(
                color = ringColor,
                start = center,
                end = tip,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = ringColor, radius = 4.dp.toPx(), center = tip)
            drawCircle(color = ringColor.copy(alpha = 0.6f), radius = 3.dp.toPx(), center = center)
        }
        Text(
            text = readout,
            style = MonoCaption,
            color = if (locked) TextMuted else TextPrimary
        )
    }
}
