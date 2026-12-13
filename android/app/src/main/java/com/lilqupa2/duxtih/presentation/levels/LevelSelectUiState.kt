package com.lilqupa2.duxtih.presentation.levels

import com.lilqupa2.duxtih.core.config.GameConfig

data class LevelTile(
    val index: Int,
    val nameResId: Int,
    val bestScore: Int,
    val unlocked: Boolean,
    val cleared: Boolean
)

data class LevelSelectUiState(
    val tiles: List<LevelTile> = emptyList(),
    val cleared: Int = 0,
    val totalGrids: Int = GameConfig.TOTAL_GRIDS
)
