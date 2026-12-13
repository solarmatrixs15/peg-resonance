package com.lilqupa2.duxtih.presentation.menu

import com.lilqupa2.duxtih.domain.model.AppSettings

data class MenuUiState(
    val bestScore: Int = 0,
    val gridsCleared: Int = 0,
    val totalGrids: Int = 0,
    val highestUnlocked: Int = 0,
    val hasReplay: Boolean = false,
    val lastPhaseDeg: Int = 0,
    val lastReleaseTick: Int = 0,
    val settings: AppSettings = AppSettings(),
    val settingsVisible: Boolean = false,
    val rulesVisible: Boolean = false
)
