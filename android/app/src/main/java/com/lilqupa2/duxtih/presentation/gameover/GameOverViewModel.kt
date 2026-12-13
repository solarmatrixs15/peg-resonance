package com.lilqupa2.duxtih.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val gridBest: Int = 0,
    val gridsCleared: Int = 0,
    val totalGrids: Int = GameConfig.TOTAL_GRIDS,
    val totalExitsClaimed: Int = 0
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(levelIndex: Int) {
        viewModelScope.launch {
            val progress = progressRepository.load()
            _state.update {
                it.copy(
                    gridBest = progress.bestPerGrid.getOrElse(levelIndex) { 0 },
                    gridsCleared = progress.gridsCleared,
                    totalExitsClaimed = progress.totalExitsClaimed
                )
            }
        }
    }
}
