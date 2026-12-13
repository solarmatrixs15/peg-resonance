package com.lilqupa2.duxtih.presentation.trace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.data.sample.SampleData
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.PegOscillator
import com.lilqupa2.duxtih.domain.repository.ReplayRepository
import com.lilqupa2.duxtih.domain.repository.SettingsRepository
import com.lilqupa2.duxtih.domain.usecase.GenerateGridUseCase
import com.lilqupa2.duxtih.domain.usecase.ProveGridSolvableUseCase
import com.lilqupa2.duxtih.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TraceViewModel(
    private val settingsRepository: SettingsRepository,
    private val replayRepository: ReplayRepository,
    private val generateGrid: GenerateGridUseCase,
    private val proveGridSolvable: ProveGridSolvableUseCase,
    private val simulateDrop: SimulateDropUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TraceUiState())
    val state: StateFlow<TraceUiState> = _state.asStateFlow()

    private var playback: Job? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val settings = settingsRepository.load()
            val stamp = replayRepository.load()
            if (stamp == null) {
                _state.update {
                    it.copy(loading = false, hasReplay = false, settings = settings)
                }
                return@launch
            }
            val definition = SampleData.definition(stamp.levelIndex)
            val phaseTicks = PegOscillator.phaseTicksOf(stamp.phaseDeg)
            val rebuilt = withContext(Dispatchers.Default) {
                val grid = rebuildGrid(stamp.levelIndex, stamp.attempt, definition.damperCount, definition.band)
                grid to simulateDrop(grid, phaseTicks, stamp.releaseTick)
            }
            _state.update {
                it.copy(
                    loading = false,
                    hasReplay = true,
                    grid = rebuilt.first,
                    trajectory = rebuilt.second,
                    frameIndex = 0,
                    levelIndex = stamp.levelIndex,
                    phaseDeg = stamp.phaseDeg,
                    releaseTick = stamp.releaseTick,
                    phaseTicks = phaseTicks,
                    settings = settings
                )
            }
        }
    }

    private fun rebuildGrid(levelIndex: Int, attempt: Int, damperCount: Int, band: Int): PegGrid {
        if (attempt < 0) return generateGrid.fallback(levelIndex)
        val candidate = generateGrid(levelIndex, attempt, damperCount, band)
        if (proveGridSolvable(candidate)) return candidate
        return candidate
    }

    fun togglePlayback() {
        if (_state.value.playing) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        if (playback != null) return
        _state.update {
            it.copy(playing = true, frameIndex = if (it.frameIndex >= it.lastIndex) 0 else it.frameIndex)
        }
        playback = viewModelScope.launch {
            val multiplier = _state.value.settings.replayTickMultiplier
            while (isActive) {
                delay(GameConfig.TICK_MS * multiplier)
                val current = _state.value
                if (current.frameIndex >= current.lastIndex) {
                    stopPlayback()
                    return@launch
                }
                _state.update { it.copy(frameIndex = it.frameIndex + 1) }
            }
        }
    }

    private fun stopPlayback() {
        playback?.cancel()
        playback = null
        _state.update { it.copy(playing = false) }
    }

    fun pause() {
        stopPlayback()
    }

    fun setFrame(index: Int) {
        stopPlayback()
        _state.update { it.copy(frameIndex = index.coerceIn(0, it.lastIndex)) }
    }

    fun stepBy(delta: Int) {
        stopPlayback()
        _state.update { it.copy(frameIndex = (it.frameIndex + delta).coerceIn(0, it.lastIndex)) }
    }

    fun jumpToStart() {
        setFrame(0)
    }

    fun jumpToEnd() {
        setFrame(_state.value.lastIndex)
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
    }
}
