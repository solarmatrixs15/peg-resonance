package com.lilqupa2.duxtih.presentation.menu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentSuccess
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.MonoCaption
import com.lilqupa2.duxtih.core.theme.SurfaceCool
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.core.theme.TextPrimary
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.ui.HudPanel
import com.lilqupa2.duxtih.core.ui.PhaseDial
import com.lilqupa2.duxtih.core.ui.ScreenBackground
import com.lilqupa2.duxtih.core.ui.SineTrace
import com.lilqupa2.duxtih.core.ui.StatCard
import com.lilqupa2.duxtih.presentation.dialog.RulesDialog
import com.lilqupa2.duxtih.presentation.dialog.SettingsDialog

@Composable
private fun pressScale(interactionSource: MutableInteractionSource): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "tileScale"
    )
    return scale
}

@Composable
private fun PlayTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource)
    val shape = RoundedCornerShape(20.dp)
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        elevation = null,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(14.dp, shape, ambientColor = AccentViolet, spotColor = AccentCyan)
            .semantics { contentDescription = label }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        listOf(AccentViolet, Color(0xFF5A1BC4), AccentCyan)
                    ),
                    shape = shape
                )
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(56.dp)
                    .alpha(0.85f)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    lineHeight = 30.sp
                )
            }
        }
    }
}

@Composable
private fun BentoTile(
    title: String,
    caption: String,
    icon: Painter,
    accent: Color,
    enabled: Boolean,
    stateLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource)
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        contentPadding = PaddingValues(14.dp),
        elevation = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceHigh.copy(alpha = 0.78f),
            disabledContainerColor = SurfaceCool.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.40f)
            .semantics {
                contentDescription = title
                if (stateLabel != null) stateDescription = stateLabel
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    lineHeight = 20.sp
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTrace: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    val sinePhase = state.lastPhaseDeg / 360f

    ScreenBackground(
        overlay = listOf(
            SurfaceHigh.copy(alpha = 0.70f),
            SurfaceCool.copy(alpha = 0.76f),
            SurfaceHigh.copy(alpha = 0.88f)
        ),
        bloomColor = AccentCyan,
        bloomX = 0.12f,
        bloomY = 0.88f,
        bloomAlpha = 0.30f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { menuViewModel.showSettings(true) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = AccentCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = { menuViewModel.showRules(true) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_info),
                        contentDescription = stringResource(R.string.cd_rules),
                        tint = AccentViolet,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )
            HudPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhaseDial(
                        phaseDeg = state.lastPhaseDeg,
                        snapStep = state.settings.phaseSnapStep,
                        locked = true,
                        readout = stringResource(R.string.deg_short, state.lastPhaseDeg),
                        stateLabel = stringResource(R.string.state_phase_preview, state.lastPhaseDeg),
                        onPhaseChange = {},
                        dialSize = 96.dp,
                        interactive = false
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.readout_phase, state.lastPhaseDeg),
                            style = MonoCaption,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.readout_tick, state.lastReleaseTick),
                            style = MonoCaption,
                            color = AccentCyan
                        )
                        SineTrace(
                            progress = sinePhase,
                            color = AccentCyan,
                            amplitude = 14.dp,
                            periods = 2f,
                            glow = false,
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .fillMaxWidth()
                                .height(44.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    title = stringResource(R.string.menu_levels),
                    caption = stringResource(R.string.menu_levels_caption, state.totalGrids),
                    icon = painterResource(R.drawable.ic_grid),
                    accent = AccentCyan,
                    enabled = true,
                    stateLabel = null,
                    onClick = onLevels,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                BentoTile(
                    title = stringResource(R.string.menu_trace),
                    caption = if (state.hasReplay) {
                        stringResource(R.string.menu_trace_caption, state.lastReleaseTick)
                    } else {
                        stringResource(R.string.menu_trace_empty)
                    },
                    icon = painterResource(R.drawable.ic_trace),
                    accent = AccentViolet,
                    enabled = state.hasReplay,
                    stateLabel = if (state.hasReplay) null else stringResource(R.string.state_disabled),
                    onClick = onTrace,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayTile(
                    label = stringResource(R.string.action_play),
                    onClick = { onPlay(state.highestUnlocked) },
                    modifier = Modifier
                        .weight(if (state.bestScore > 0) 1.62f else 1f)
                        .fillMaxHeight()
                )
                if (state.bestScore > 0) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            label = stringResource(R.string.stat_best),
                            value = state.bestScore.toString(),
                            accent = AccentSuccess,
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_grid),
                            value = stringResource(
                                R.string.fmt_progress,
                                state.gridsCleared,
                                state.totalGrids
                            ),
                            accent = AccentCyan,
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        if (state.settingsVisible) {
            SettingsDialog(
                settings = state.settings,
                onSnapStep = menuViewModel::onSnapStep,
                onGhostTrajectory = menuViewModel::onGhostTrajectory,
                onReplaySpeed = menuViewModel::onReplaySpeed,
                onDismiss = { menuViewModel.showSettings(false) }
            )
        }
        if (state.rulesVisible) {
            RulesDialog(onDismiss = { menuViewModel.showRules(false) })
        }
    }
}
