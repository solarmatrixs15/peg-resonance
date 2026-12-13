package com.lilqupa2.duxtih.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.AppSettings
import com.lilqupa2.duxtih.domain.repository.ProgressRepository
import com.lilqupa2.duxtih.domain.repository.ReplayRepository
import com.lilqupa2.duxtih.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val replayRepository: ReplayRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val settings = settingsRepository.load()
            val stamp = replayRepository.load()
            _state.update {
                it.copy(
                    bestScore = progress.bestScore,
                    gridsCleared = progress.gridsCleared,
                    totalGrids = GameConfig.TOTAL_GRIDS,
                    highestUnlocked = progress.highestUnlocked,
                    hasReplay = stamp != null,
                    lastPhaseDeg = stamp?.phaseDeg ?: 0,
                    lastReleaseTick = stamp?.releaseTick ?: 0,
                    settings = settings
                )
            }
        }
    }

    fun showSettings(visible: Boolean) {
        _state.update { it.copy(settingsVisible = visible) }
    }

    fun showRules(visible: Boolean) {
        _state.update { it.copy(rulesVisible = visible) }
    }

    fun onSnapStep(step: Int) {
        storeSettings { it.copy(phaseSnapStep = step) }
    }

    fun onGhostTrajectory(enabled: Boolean) {
        storeSettings { it.copy(ghostTrajectory = enabled) }
    }

    fun onReplaySpeed(index: Int) {
        storeSettings { it.copy(replaySpeedIndex = index) }
    }

    private fun storeSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val updated = transform(_state.value.settings)
            settingsRepository.store(updated)
            _state.update { it.copy(settings = updated) }
        }
    }
}
