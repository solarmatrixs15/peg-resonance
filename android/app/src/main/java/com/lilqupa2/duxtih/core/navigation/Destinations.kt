package com.lilqupa2.duxtih.core.navigation

import com.lilqupa2.duxtih.domain.model.RunResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val levelIndex: Int) : Screen

    data class GameOver(val result: RunResult) : Screen

    data object Trace : Screen

    data object LevelSelect : Screen
}
