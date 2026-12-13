package com.lilqupa2.duxtih.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilqupa2.duxtih.data.sample.SampleData
import com.lilqupa2.duxtih.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LevelSelectViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LevelSelectUiState())
    val state: StateFlow<LevelSelectUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val tiles = SampleData.grids.map { definition ->
                val best = progress.bestPerGrid.getOrElse(definition.index) { 0 }
                LevelTile(
                    index = definition.index,
                    nameResId = definition.nameResId,
                    bestScore = best,
                    unlocked = definition.index <= progress.highestUnlocked,
                    cleared = best > 0
                )
            }
            _state.update {
                it.copy(tiles = tiles, cleared = tiles.count { tile -> tile.cleared })
            }
        }
    }
}
