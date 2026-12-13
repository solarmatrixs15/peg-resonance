package com.lilqupa2.duxtih.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.BackgroundBase
import com.lilqupa2.duxtih.core.theme.SurfaceCool
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.ui.ScreenBackground
import com.lilqupa2.duxtih.core.ui.SineTrace

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }

    val transition = rememberInfiniteTransition(label = "splashDecor")
    val waveSweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "waveSweep"
    )
    val ringPulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1700), RepeatMode.Reverse),
        label = "ringPulse"
    )
    val scanDrift by transition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(3400), RepeatMode.Reverse),
        label = "scanDrift"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 180f),
        label = "logoScale"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(620),
        label = "titleAlpha"
    )

    ScreenBackground(
        overlay = listOf(
            BackgroundBase.copy(alpha = 0.92f),
            SurfaceHigh.copy(alpha = 0.94f),
            BackgroundBase.copy(alpha = 0.97f)
        ),
        bloomColor = AccentViolet,
        bloomX = 0.5f,
        bloomY = 0.38f,
        bloomAlpha = 0.30f
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height * 0.5f + scanDrift
            drawLine(
                color = AccentCyan.copy(alpha = 0.14f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f
            )
            drawLine(
                color = SurfaceCool.copy(alpha = 0.30f),
                start = Offset(0f, y + 120f),
                end = Offset(size.width, y + 120f),
                strokeWidth = 1f
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(236.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        color = AccentCyan.copy(alpha = 0.10f),
                        radius = 74.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = AccentViolet.copy(alpha = 0.50f),
                        radius = 92.dp.toPx() * ringPulse,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = AccentViolet.copy(alpha = 0.28f),
                        radius = 118.dp.toPx() * ringPulse,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                        }
                )
            }
            SineTrace(
                progress = waveSweep,
                color = AccentCyan,
                amplitude = 22.dp,
                periods = 2f,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(292.dp)
                    .height(58.dp)
            )
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .alpha(titleAlpha),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = AccentViolet.copy(alpha = 0.45f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(y = 2.dp)
                )
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .alpha(titleAlpha)
            )
            Spacer(modifier = Modifier.height(34.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(196.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = AccentCyan,
                trackColor = AccentCyan.copy(alpha = 0.15f)
            )
            Text(
                text = stringResource(R.string.splash_status),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
            )
        }
    }
}
