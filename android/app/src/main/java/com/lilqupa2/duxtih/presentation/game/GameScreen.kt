package com.lilqupa2.duxtih.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentDanger
import com.lilqupa2.duxtih.core.theme.AccentSuccess
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.BackgroundBase
import com.lilqupa2.duxtih.core.theme.BorderCyan
import com.lilqupa2.duxtih.core.theme.GlassLow
import com.lilqupa2.duxtih.core.theme.HairLine
import com.lilqupa2.duxtih.core.theme.HeaderScrim
import com.lilqupa2.duxtih.core.theme.MonoCaption
import com.lilqupa2.duxtih.core.theme.SurfaceCool
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.theme.VioletTint
import com.lilqupa2.duxtih.core.ui.BoardRender
import com.lilqupa2.duxtih.core.ui.boardWidthFor
import com.lilqupa2.duxtih.core.ui.ExitRibbon
import com.lilqupa2.duxtih.core.ui.HudPanel
import com.lilqupa2.duxtih.core.ui.PhaseDial
import com.lilqupa2.duxtih.core.ui.PrimaryButton
import com.lilqupa2.duxtih.core.ui.ResonanceBoard
import com.lilqupa2.duxtih.core.ui.ScreenBackground
import com.lilqupa2.duxtih.core.ui.StatCard
import com.lilqupa2.duxtih.domain.model.RunResult
import com.lilqupa2.duxtih.presentation.dialog.PauseDialog

@Composable
private fun TickScrubber(
    value: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pick: (Float, Float) -> Unit = { x, width ->
        val fraction = (x / width).coerceIn(0f, 1f)
        onChange((fraction * (GameConfig.OSC_PERIOD_TICKS - 1)).toInt())
    }
    val gestures = if (enabled) {
        Modifier
            .pointerInput(enabled) {
                detectTapGestures { position -> pick(position.x, size.width.toFloat()) }
            }
            .pointerInput(enabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    pick(change.position.x, size.width.toFloat())
                }
            }
    } else {
        Modifier
    }
    Canvas(modifier = modifier.then(gestures)) {
        val step = size.width / GameConfig.OSC_PERIOD_TICKS
        for (mark in 0 until GameConfig.OSC_PERIOD_TICKS) {
            val x = step * (mark + 0.5f)
            val major = mark % 6 == 0
            val length = if (major) size.height * 0.62f else size.height * 0.34f
            drawLine(
                color = (if (major) AccentCyan else TextMuted).copy(alpha = 0.55f),
                start = Offset(x, size.height / 2f - length / 2f),
                end = Offset(x, size.height / 2f + length / 2f),
                strokeWidth = 1.5f
            )
        }
        val activeX = step * (value + 0.5f)
        drawLine(
            color = if (enabled) AccentCyan else TextMuted,
            start = Offset(activeX, 0f),
            end = Offset(activeX, size.height),
            strokeWidth = 3.dp.toPx()
        )
    }
}

@Composable
fun GameScreen(
    levelIndex: Int,
    onFinished: (RunResult) -> Unit,
    onMenu: () -> Unit,
    onTrace: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(levelIndex) {
        gameViewModel.start(levelIndex)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onFinished(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    val chargesLabel = stringResource(R.string.fmt_charges, state.charges, GameConfig.CHARGES)
    val resonanceLabel = stringResource(R.string.fmt_resonance, state.resonance)
    val phaseReadout = stringResource(R.string.deg_short, state.phaseDeg)
    val phaseStateLabel = if (state.phaseLocked) {
        stringResource(R.string.state_locked)
    } else {
        stringResource(R.string.state_phase_preview, state.phaseDeg)
    }

    ScreenBackground(
        overlay = listOf(
            BackgroundBase.copy(alpha = 0.86f),
            SurfaceCool.copy(alpha = 0.78f),
            SurfaceHigh.copy(alpha = 0.90f)
        ),
        bloomColor = AccentViolet,
        bloomX = 0.82f,
        bloomY = 0.18f,
        bloomAlpha = 0.22f
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val boardWidth = minOf(maxWidth - 32.dp, 340.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                Surface(color = HeaderScrim, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.icon_home),
                                    contentDescription = stringResource(R.string.cd_home),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.readout_grid, state.levelIndex + 1),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.readout_seed, state.seed),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            IconButton(
                                onClick = { gameViewModel.openPause() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.icon_pause),
                                    contentDescription = stringResource(R.string.cd_pause),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(VioletTint)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_charge),
                        value = chargesLabel,
                        accent = AccentViolet,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.score > 0) {
                        StatCard(
                            label = stringResource(R.string.stat_score),
                            value = state.score.toString(),
                            accent = AccentSuccess,
                            compact = true,
                            polite = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    StatCard(
                        label = stringResource(R.string.stat_resonance),
                        value = resonanceLabel,
                        accent = AccentCyan,
                        compact = true,
                        polite = true,
                        modifier = Modifier.weight(1f)
                    )
                    ExitRibbon(
                        marked = state.markedExits,
                        claimed = state.claimed,
                        gateSize = 18.dp,
                        gap = 4.dp,
                        contentDescription = stringResource(R.string.cd_exits)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.drift > 0) {
                        Text(
                            text = stringResource(
                                R.string.drift_warning,
                                state.drift,
                                GameConfig.DRIFT_LIMIT
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentDanger,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    } else if (state.autoRelease) {
                        Text(
                            text = stringResource(R.string.auto_release),
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentCyan
                        )
                    }
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 248.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSize = boardWidthFor(maxWidth - 32.dp, maxHeight - 8.dp, 340.dp)
                    val grid = state.grid
                    if (grid == null) {
                        HudPanel(
                            modifier = Modifier
                                .width(boardSize)
                                .height(200.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = AccentCyan)
                                Text(
                                    text = stringResource(R.string.calibrating),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(top = 14.dp)
                                )
                            }
                        }
                    } else {
                        ResonanceBoard(
                            render = BoardRender(
                                grid = grid,
                                tick = state.renderTick,
                                phaseTicks = state.phaseTicks,
                                orb = state.orb,
                                trail = state.trail,
                                ghost = state.ghost,
                                claimed = state.claimed,
                                flashExit = state.flashExit,
                                flashClaimed = state.flashClaimed,
                                overdrive = state.overdrive
                            ),
                            boardWidth = boardSize
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .width(boardWidth)
                    .height(216.dp),
                shape = RoundedCornerShape(22.dp),
                color = GlassLow,
                border = BorderStroke(1.dp, BorderCyan),
                shadowElevation = 16.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PhaseDial(
                            phaseDeg = state.phaseDeg,
                            snapStep = state.settings.phaseSnapStep,
                            locked = state.phaseLocked,
                            readout = phaseReadout,
                            stateLabel = phaseStateLabel,
                            onPhaseChange = gameViewModel::onPhaseChange,
                            dialSize = 104.dp,
                            interactive = state.phase == GamePhase.Idle
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.readout_tick, state.releaseTick),
                                style = MonoCaption,
                                color = AccentCyan
                            )
                            TickScrubber(
                                value = state.releaseTick,
                                enabled = state.phase == GamePhase.Idle,
                                onChange = gameViewModel::onReleaseTick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .padding(vertical = 2.dp)
                            )
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { gameViewModel.onReleaseTick(state.releaseTick - 1) },
                                    enabled = state.phase == GamePhase.Idle,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    border = BorderStroke(1.dp, HairLine),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SurfaceHigh.copy(alpha = 0.7f),
                                        contentColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.tick_minus),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                OutlinedButton(
                                    onClick = { gameViewModel.onReleaseTick(state.releaseTick + 1) },
                                    enabled = state.phase == GamePhase.Idle,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    border = BorderStroke(1.dp, HairLine),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SurfaceHigh.copy(alpha = 0.7f),
                                        contentColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.tick_plus),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.game_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 4.dp)
                    )
                    PrimaryButton(
                        text = stringResource(R.string.action_drop),
                        onClick = gameViewModel::onDrop,
                        enabled = state.phase == GamePhase.Idle,
                        icon = painterResource(R.drawable.ic_arrow_down),
                        stateLabel = if (state.phase == GamePhase.Dropping) {
                            stringResource(R.string.state_dropping)
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (state.paused) {
                PauseDialog(
                    chargesLabel = stringResource(R.string.pause_charges, state.charges),
                    phaseLabel = stringResource(R.string.readout_phase, state.phaseDeg),
                    onResume = { gameViewModel.closePause() },
                    onTrace = {
                        gameViewModel.closePause()
                        onTrace()
                    },
                    onMenu = onMenu
                )
            }
        }
    }
}
