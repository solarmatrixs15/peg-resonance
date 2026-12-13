package com.lilqupa2.duxtih.presentation.gameover

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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
import com.lilqupa2.duxtih.core.theme.SurfaceLow
import com.lilqupa2.duxtih.core.theme.TextSecondary
import com.lilqupa2.duxtih.core.ui.ExitRibbon
import com.lilqupa2.duxtih.core.ui.HudPanel
import com.lilqupa2.duxtih.core.ui.PrimaryButton
import com.lilqupa2.duxtih.core.ui.ScreenBackground
import com.lilqupa2.duxtih.core.ui.SecondaryButton
import com.lilqupa2.duxtih.core.ui.StatCard
import com.lilqupa2.duxtih.domain.model.RunResult
import com.lilqupa2.duxtih.domain.model.Verdict

private data class ResultStat(val label: String, val value: String, val accent: Color)

@Composable
fun GameOverScreen(
    result: RunResult,
    onPlayAgain: () -> Unit,
    onTrace: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.load(result.levelIndex)
    }

    val animatedScore by animateIntAsState(
        targetValue = result.score,
        animationSpec = tween(700),
        label = "scoreCount"
    )

    val won = result.verdict == Verdict.RESONANCE_LOCKED
    val verdictColor = if (won) AccentSuccess else AccentDanger
    val verdictText = when (result.verdict) {
        Verdict.RESONANCE_LOCKED -> stringResource(R.string.verdict_locked)
        Verdict.CHARGE_DEPLETED -> stringResource(R.string.verdict_depleted)
        Verdict.PHASE_DRIFT -> stringResource(R.string.verdict_drift)
    }

    val stats = buildList {
        add(
            ResultStat(
                stringResource(R.string.stat_peak),
                stringResource(R.string.fmt_resonance, result.peakResonance),
                AccentCyan
            )
        )
        if (result.score > 0) {
            add(
                ResultStat(
                    stringResource(R.string.stat_score),
                    animatedScore.toString(),
                    AccentSuccess
                )
            )
        }
        if (result.bestScore > 0) {
            add(
                ResultStat(
                    stringResource(R.string.stat_best),
                    result.bestScore.toString(),
                    AccentViolet
                )
            )
        }
    }

    ScreenBackground(
        overlay = listOf(
            SurfaceLow.copy(alpha = 0.94f),
            BackgroundBase.copy(alpha = 0.97f)
        ),
        bloomColor = verdictColor,
        bloomX = 0.5f,
        bloomY = 0.30f,
        bloomAlpha = 0.18f
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cardWidth = minOf(maxWidth - 32.dp, 340.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                HudPanel(
                    modifier = Modifier.width(cardWidth),
                    shape = RoundedCornerShape(24.dp),
                    borderColor = AccentCyan.copy(alpha = 0.35f),
                    elevation = 18.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = verdictText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = verdictColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        Text(
                            text = stringResource(
                                R.string.result_subline,
                                result.levelIndex + 1,
                                result.claimedExits.size,
                                GameConfig.MARKED_EXITS
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        ExitRibbon(
                            marked = result.markedExits,
                            claimed = result.claimedExits,
                            gateSize = 30.dp,
                            contentDescription = stringResource(R.string.cd_exits),
                            modifier = Modifier.padding(top = 14.dp)
                        )
                        if (stats.size >= 2) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                stats.forEach { stat ->
                                    StatCard(
                                        label = stat.label,
                                        value = stat.value,
                                        accent = stat.accent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        if (result.harmonicBonus > 0) {
                            Text(
                                text = stringResource(R.string.bonus_harmonic, result.harmonicBonus),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentSuccess,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                        if (result.clearBonus > 0) {
                            Text(
                                text = stringResource(R.string.bonus_clear, result.clearBonus),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyan,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        if (result.unlockedNext) {
                            Text(
                                text = stringResource(R.string.unlocked_next, result.levelIndex + 2),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentViolet,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.result_progress,
                                state.gridsCleared,
                                state.totalGrids,
                                state.totalExitsClaimed
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .alpha(0.9f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                PrimaryButton(
                    text = stringResource(R.string.action_play_again),
                    onClick = onPlayAgain,
                    modifier = Modifier.width(cardWidth)
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.action_trace),
                    onClick = onTrace,
                    modifier = Modifier.width(cardWidth)
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.action_menu),
                    onClick = onMenu,
                    leadingImage = painterResource(R.drawable.icon_home),
                    modifier = Modifier.width(cardWidth)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
