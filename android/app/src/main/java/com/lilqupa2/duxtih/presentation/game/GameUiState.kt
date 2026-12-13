package com.lilqupa2.duxtih.presentation.game

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.AppSettings
import com.lilqupa2.duxtih.domain.model.Frame
import com.lilqupa2.duxtih.domain.model.PegGrid

enum class GamePhase { Calibrating, Idle, Dropping, Finished }

data class GameUiState(
    val levelIndex: Int = 0,
    val levelNameResId: Int = 0,
    val seed: Int = 0,
    val phase: GamePhase = GamePhase.Calibrating,
    val grid: PegGrid? = null,
    val boardTick: Int = 0,
    val flightTick: Int = 0,
    val phaseDeg: Int = 90,
    val phaseTicks: Int = 0,
    val phaseLocked: Boolean = false,
    val releaseTick: Int = 0,
    val charges: Int = GameConfig.CHARGES,
    val score: Int = 0,
    val resonance: Float = 1f,
    val peakResonance: Float = 1f,
    val claimed: List<Int> = emptyList(),
    val drift: Int = 0,
    val orb: Frame? = null,
    val trail: List<Frame> = emptyList(),
    val ghost: List<Frame> = emptyList(),
    val flashExit: Int = -1,
    val flashClaimed: Boolean = false,
    val autoRelease: Boolean = false,
    val paused: Boolean = false,
    val settings: AppSettings = AppSettings()
) {
    val markedExits: List<Int>
        get() = grid?.markedExits ?: emptyList()

    val overdrive: Boolean
        get() = resonance >= GameConfig.RESONANCE_MAX

    val renderTick: Int
        get() = if (phase == GamePhase.Dropping) releaseTick + flightTick else boardTick
}
