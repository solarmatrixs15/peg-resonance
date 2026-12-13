package com.lilqupa2.duxtih.presentation.trace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.BackgroundBase
import com.lilqupa2.duxtih.core.theme.BorderCyan
import com.lilqupa2.duxtih.core.theme.GlassLow
import com.lilqupa2.duxtih.core.theme.HairLine
import com.lilqupa2.duxtih.core.theme.MonoCaption
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.ui.BoardRender
import com.lilqupa2.duxtih.core.ui.boardWidthFor
import com.lilqupa2.duxtih.core.ui.HudPanel
import com.lilqupa2.duxtih.core.ui.PrimaryButton
import com.lilqupa2.duxtih.core.ui.ResonanceBoard
import com.lilqupa2.duxtih.core.ui.ScreenBackground

@Composable
private fun TransportButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, HairLine),
        contentPadding = PaddingValues(horizontal = 2.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceHigh.copy(alpha = 0.7f),
            contentColor = TextPrimary
        ),
        modifier = modifier.height(52.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun TraceScreen(
    onBack: () -> Unit,
    onStartGrid: (Int) -> Unit
) {
    val traceViewModel: TraceViewModel = viewModel(factory = AppViewModelFactory)
    val state by traceViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        traceViewModel.load()
    }
    DisposableEffect(Unit) {
        onDispose { traceViewModel.pause() }
    }

    ScreenBackground(
        overlay = listOf(
            BackgroundBase.copy(alpha = 0.95f),
            BackgroundBase.copy(alpha = 0.95f)
        ),
        bloomColor = AccentCyan,
        bloomX = 0.5f,
        bloomY = 0.42f,
        bloomAlpha = 0.12f
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pitch = 24.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = AccentCyan.copy(alpha = 0.07f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += pitch
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = AccentCyan.copy(alpha = 0.07f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += pitch
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Image(
                            painter = painterResource(R.drawable.icon_home),
                            contentDescription = stringResource(R.string.cd_home),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.trace_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(
                            R.string.trace_stamp,
                            state.levelIndex + 1,
                            state.phaseDeg,
                            state.releaseTick
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.End
                    )
                }
                val grid = state.grid
                val trajectory = state.trajectory
                if (state.loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AccentCyan)
                    }
                } else if (grid == null || trajectory == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        HudPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.trace_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stringResource(R.string.trace_empty_body),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        PrimaryButton(
                            text = stringResource(R.string.action_new_drop),
                            onClick = { onStartGrid(state.levelIndex) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val boardSize = boardWidthFor(maxWidth - 48.dp, maxHeight - 8.dp, 300.dp)
                        ResonanceBoard(
                            render = BoardRender(
                                grid = grid,
                                tick = state.releaseTick + state.frameIndex,
                                phaseTicks = state.phaseTicks,
                                orb = state.currentFrame,
                                path = state.frames,
                                playedUpTo = state.frameIndex,
                                contacts = trajectory.contacts,
                                claimed = listOf(trajectory.exitIndex)
                            ),
                            boardWidth = boardSize,
                            onContactTap = traceViewModel::setFrame
                        )
                    }
                    val frame = state.currentFrame
                    val frameLabel = stringResource(
                        R.string.trace_frame,
                        state.frameIndex,
                        state.lastIndex
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.trace_frame,
                                state.frameIndex,
                                state.lastIndex
                            ),
                            style = MonoCaption,
                            color = AccentCyan
                        )
                        Text(
                            text = stringResource(
                                R.string.trace_orb,
                                frame?.x ?: 0f,
                                frame?.y ?: 0f
                            ),
                            style = MonoCaption,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = stringResource(R.string.trace_vy, frame?.vy ?: 0f),
                                style = MonoCaption,
                                color = TextSecondary
                            )
                            Text(
                                text = stringResource(
                                    R.string.trace_resonance,
                                    frame?.resonance ?: 1f
                                ),
                                style = MonoCaption,
                                color = AccentViolet
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp)
                            .height(190.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = GlassLow,
                        border = BorderStroke(1.dp, BorderCyan),
                        shadowElevation = 14.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Slider(
                                value = state.frameIndex.toFloat(),
                                onValueChange = { value -> traceViewModel.setFrame(value.toInt()) },
                                valueRange = 0f..state.lastIndex.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = AccentCyan,
                                    activeTrackColor = AccentCyan,
                                    inactiveTrackColor = HairLine
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .semantics {
                                        stateDescription = frameLabel
                                    }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TransportButton(
                                    label = stringResource(R.string.action_first),
                                    onClick = traceViewModel::jumpToStart,
                                    modifier = Modifier.weight(1f)
                                )
                                TransportButton(
                                    label = stringResource(R.string.action_prev),
                                    onClick = { traceViewModel.stepBy(-1) },
                                    modifier = Modifier.weight(1f)
                                )
                                TransportButton(
                                    label = stringResource(R.string.action_next),
                                    onClick = { traceViewModel.stepBy(1) },
                                    modifier = Modifier.weight(1f)
                                )
                                TransportButton(
                                    label = stringResource(R.string.action_last),
                                    onClick = traceViewModel::jumpToEnd,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            PrimaryButton(
                                text = if (state.playing) {
                                    stringResource(R.string.action_hold_frames)
                                } else {
                                    stringResource(R.string.action_run_frames)
                                },
                                onClick = traceViewModel::togglePlayback,
                                height = 54.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
