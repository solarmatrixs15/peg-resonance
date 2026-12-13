package com.lilqupa2.duxtih.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.data.sample.SampleData
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.PegOscillator
import com.lilqupa2.duxtih.domain.model.ReplayStamp
import com.lilqupa2.duxtih.domain.model.RunResult
import com.lilqupa2.duxtih.domain.model.Trajectory
import com.lilqupa2.duxtih.domain.model.Verdict
import com.lilqupa2.duxtih.domain.repository.ReplayRepository
import com.lilqupa2.duxtih.domain.repository.SettingsRepository
import com.lilqupa2.duxtih.domain.usecase.AdvanceProgressUseCase
import com.lilqupa2.duxtih.domain.usecase.GenerateGridUseCase
import com.lilqupa2.duxtih.domain.usecase.ProveGridSolvableUseCase
import com.lilqupa2.duxtih.domain.usecase.ScoreClaimUseCase
import com.lilqupa2.duxtih.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val settingsRepository: SettingsRepository,
    private val replayRepository: ReplayRepository,
    private val generateGrid: GenerateGridUseCase,
    private val proveGridSolvable: ProveGridSolvableUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val scoreClaim: ScoreClaimUseCase,
    private val advanceProgress: AdvanceProgressUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loop: Job? = null
    private var trajectory: Trajectory? = null
    private var flightTick = 0
    private var idleTicks = 0
    private var flashTicks = 0
    private var quietTicks = 0
    private var claimOrder = mutableListOf<Int>()
    private var preparedLevel = -1

    fun start(levelIndex: Int) {
        val current = _state.value
        if (preparedLevel == levelIndex && current.phase != GamePhase.Finished && current.grid != null) {
            resume()
            return
        }
        preparedLevel = levelIndex
        prepare(levelIndex)
    }

    fun resume() {
        if (_state.value.phase == GamePhase.Finished) return
        wake()
        _state.update { it.copy(paused = false) }
        startLoop()
    }

    fun pause() {
        loop?.cancel()
        loop = null
    }

    fun openPause() {
        _state.update { it.copy(paused = true) }
    }

    fun closePause() {
        wake()
        _state.update { it.copy(paused = false) }
    }

    private fun prepare(levelIndex: Int) {
        pause()
        trajectory = null
        flightTick = 0
        idleTicks = 0
        flashTicks = 0
        quietTicks = 0
        claimOrder = mutableListOf()
        val definition = SampleData.definition(levelIndex)
        val settings = settingsRepository.load()
        _state.value = GameUiState(
            levelIndex = levelIndex,
            levelNameResId = definition.nameResId,
            phase = GamePhase.Calibrating,
            phaseDeg = 90,
            phaseTicks = PegOscillator.phaseTicksOf(90),
            settings = settings
        )
        startLoop()
        viewModelScope.launch {
            val built = withContext(Dispatchers.Default) {
                buildGrid(levelIndex, definition.damperCount, definition.band)
            }
            val startDeg = snapped(built.second, settings.phaseSnapStep)
            _state.update {
                it.copy(
                    grid = built.first,
                    seed = built.first.seed,
                    phaseDeg = startDeg,
                    phaseTicks = PegOscillator.phaseTicksOf(startDeg),
                    phase = GamePhase.Idle
                )
            }
            refreshGhost()
        }
    }

    private fun snapped(degrees: Int, step: Int): Int {
        val safeStep = if (step < 1) 1 else step
        return ((degrees / safeStep) * safeStep % 360 + 360) % 360
    }

    private fun buildGrid(levelIndex: Int, damperCount: Int, band: Int): Pair<PegGrid, Int> {
        var attempt = 0
        while (attempt < GameConfig.MAX_GRID_ATTEMPTS) {
            val candidate = generateGrid(levelIndex, attempt, damperCount, band)
            val solvingPhase = proveGridSolvable.solvingPhaseDeg(candidate)
            if (solvingPhase >= 0) return candidate to solvingPhase
            attempt++
        }
        val fallback = generateGrid.fallback(levelIndex)
        val fallbackPhase = proveGridSolvable.solvingPhaseDeg(fallback)
        return fallback to if (fallbackPhase >= 0) fallbackPhase else 90
    }

    private fun startLoop() {
        if (loop != null) return
        loop = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                tick()
            }
        }
    }

    private fun tick() {
        val current = _state.value
        if (current.paused) return
        if (flashTicks > 0) {
            flashTicks--
            if (flashTicks == 0) _state.update { it.copy(flashExit = -1, flashClaimed = false) }
        }
        when (current.phase) {
            GamePhase.Calibrating -> advanceBoard()
            GamePhase.Idle -> {
                idleTicks++
                advanceBoard()
                if (idleTicks * GameConfig.TICK_MS >= GameConfig.IDLE_RELEASE_MS) release(true)
            }
            GamePhase.Dropping -> advanceFlight()
            GamePhase.Finished -> Unit
        }
    }

    private fun advanceBoard() {
        if (quietTicks >= GameConfig.QUIESCE_TICKS) return
        quietTicks++
        _state.update { it.copy(boardTick = it.boardTick + 1) }
    }

    private fun wake() {
        quietTicks = 0
        idleTicks = 0
    }

    fun onPhaseChange(degrees: Int) {
        val current = _state.value
        if (current.phaseLocked || current.phase != GamePhase.Idle) return
        wake()
        _state.update {
            it.copy(phaseDeg = degrees, phaseTicks = PegOscillator.phaseTicksOf(degrees))
        }
        refreshGhost()
    }

    fun onReleaseTick(value: Int) {
        val current = _state.value
        if (current.phase != GamePhase.Idle) return
        wake()
        val wrapped = ((value % GameConfig.OSC_PERIOD_TICKS) + GameConfig.OSC_PERIOD_TICKS) %
            GameConfig.OSC_PERIOD_TICKS
        _state.update { it.copy(releaseTick = wrapped) }
        refreshGhost()
    }

    fun onDrop() {
        if (_state.value.phase != GamePhase.Idle) return
        release(false)
    }

    private fun refreshGhost() {
        val current = _state.value
        val grid = current.grid
        if (grid == null || !current.settings.ghostTrajectory) {
            _state.update { it.copy(ghost = emptyList()) }
            return
        }
        viewModelScope.launch {
            val predicted = withContext(Dispatchers.Default) {
                simulateDrop(grid, current.phaseTicks, current.releaseTick).frames
            }
            _state.update { it.copy(ghost = predicted) }
        }
    }

    private fun release(auto: Boolean) {
        val current = _state.value
        val grid = current.grid ?: return
        if (current.charges <= 0) return
        wake()
        flightTick = 0
        val flight = simulateDrop(grid, current.phaseTicks, current.releaseTick)
        trajectory = flight
        replayRepository.store(
            ReplayStamp(
                levelIndex = current.levelIndex,
                attempt = if (grid.isFallback) -1 else grid.attempt,
                phaseDeg = current.phaseDeg,
                releaseTick = current.releaseTick,
                exitIndex = flight.exitIndex
            )
        )
        _state.update {
            it.copy(
                phase = GamePhase.Dropping,
                phaseLocked = true,
                charges = it.charges - 1,
                orb = flight.frames.firstOrNull(),
                trail = emptyList(),
                ghost = emptyList(),
                autoRelease = auto,
                resonance = 1f
            )
        }
    }

    private fun advanceFlight() {
        val flight = trajectory ?: return
        flightTick++
        if (flightTick >= flight.frames.size) {
            resolve(flight)
            return
        }
        val frame = flight.frames[flightTick]
        val from = (flightTick - GameConfig.TRAIL_SAMPLES).coerceAtLeast(0)
        val trail = flight.frames.subList(from, flightTick).toList()
        _state.update {
            it.copy(
                boardTick = it.boardTick + 1,
                flightTick = flightTick,
                orb = frame,
                trail = trail,
                resonance = frame.resonance,
                peakResonance = maxOf(it.peakResonance, frame.resonance)
            )
        }
    }

    private fun resolve(flight: Trajectory) {
        val current = _state.value
        val grid = current.grid ?: return
        val exit = flight.exitIndex
        val claimable = grid.markedExits.contains(exit) && !current.claimed.contains(exit)
        var score = current.score
        var claimed = current.claimed
        var drift = current.drift
        if (claimable) {
            score += scoreClaim(flight.peakResonance)
            claimed = claimed + exit
            claimOrder.add(exit)
            drift = 0
        } else if (!current.autoRelease) {
            drift++
        }
        val chargesLeft = current.charges
        val allClaimed = claimed.size >= GameConfig.MARKED_EXITS
        val verdict = when {
            allClaimed -> Verdict.RESONANCE_LOCKED
            drift >= GameConfig.DRIFT_LIMIT -> Verdict.PHASE_DRIFT
            chargesLeft <= 0 -> Verdict.CHARGE_DEPLETED
            else -> null
        }
        flashTicks = 26
        trajectory = null
        flightTick = 0
        wake()
        val finalScore = score
        val finalClaimed = claimed
        _state.update {
            it.copy(
                phase = if (verdict == null) GamePhase.Idle else GamePhase.Finished,
                score = finalScore,
                claimed = finalClaimed,
                drift = drift,
                flashExit = exit,
                flashClaimed = claimable,
                orb = null,
                trail = emptyList(),
                flightTick = 0,
                resonance = 1f,
                peakResonance = maxOf(it.peakResonance, flight.peakResonance),
                autoRelease = false
            )
        }
        if (verdict == null) {
            refreshGhost()
        } else {
            finish(verdict, finalScore, finalClaimed, chargesLeft, grid, flight.peakResonance)
        }
    }

    private fun finish(
        verdict: Verdict,
        score: Int,
        claimed: List<Int>,
        chargesLeft: Int,
        grid: PegGrid,
        peak: Float
    ) {
        val cleared = verdict == Verdict.RESONANCE_LOCKED
        val harmonic = if (cleared) scoreClaim.harmonicBonus(claimOrder) else 0
        val bonus = if (cleared) scoreClaim.clearBonus(chargesLeft) else 0
        val total = score + harmonic + bonus
        viewModelScope.launch {
            val progress = advanceProgress(grid.levelIndex, total, cleared, claimed.size)
            pause()
            _events.send(
                GameEvent.Finished(
                    RunResult(
                        levelIndex = grid.levelIndex,
                        verdict = verdict,
                        score = total,
                        harmonicBonus = harmonic,
                        clearBonus = bonus,
                        claimedExits = claimed,
                        markedExits = grid.markedExits,
                        peakResonance = maxOf(peak, _state.value.peakResonance),
                        chargesLeft = chargesLeft,
                        bestScore = progress.bestScore,
                        unlockedNext = cleared && grid.levelIndex + 1 < GameConfig.TOTAL_GRIDS
                    )
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        pause()
    }
}
