package com.lilqupa2.duxtih.presentation.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilqupa2.duxtih.core.di.AppViewModelFactory
import com.lilqupa2.duxtih.core.navigation.Screen
import com.lilqupa2.duxtih.core.theme.BackgroundBase
import com.lilqupa2.duxtih.presentation.game.GameScreen
import com.lilqupa2.duxtih.presentation.gameover.GameOverScreen
import com.lilqupa2.duxtih.presentation.levels.LevelSelectScreen
import com.lilqupa2.duxtih.presentation.menu.MenuScreen
import com.lilqupa2.duxtih.presentation.splash.SplashScreen
import com.lilqupa2.duxtih.presentation.trace.TraceScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    BackHandler(enabled = screen !is Screen.Splash) {
        if (!appViewModel.back()) activity?.finish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (slideInHorizontally(tween(380)) { it / 4 } + fadeIn(tween(380))) togetherWith
                        (slideOutHorizontally(tween(300)) { -it / 6 } + fadeOut(tween(260)))
                } else {
                    fadeIn(tween(420)) togetherWith fadeOut(tween(300))
                }
            },
            label = "screenTransition"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.replace(Screen.Menu) }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { levelIndex -> appViewModel.navigate(Screen.Game(levelIndex)) },
                    onLevels = { appViewModel.navigate(Screen.LevelSelect) },
                    onTrace = { appViewModel.navigate(Screen.Trace) }
                )

                is Screen.Game -> GameScreen(
                    levelIndex = current.levelIndex,
                    onFinished = { result -> appViewModel.swap(Screen.GameOver(result)) },
                    onMenu = { appViewModel.popTo(Screen.Menu) },
                    onTrace = { appViewModel.navigate(Screen.Trace) }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = { appViewModel.swap(Screen.Game(current.result.levelIndex)) },
                    onTrace = { appViewModel.navigate(Screen.Trace) },
                    onMenu = { appViewModel.popTo(Screen.Menu) }
                )

                is Screen.Trace -> TraceScreen(
                    onBack = { if (!appViewModel.back()) appViewModel.popTo(Screen.Menu) },
                    onStartGrid = { levelIndex -> appViewModel.swap(Screen.Game(levelIndex)) }
                )

                is Screen.LevelSelect -> LevelSelectScreen(
                    onSelect = { levelIndex -> appViewModel.swap(Screen.Game(levelIndex)) },
                    onBack = { if (!appViewModel.back()) appViewModel.popTo(Screen.Menu) }
                )
            }
        }
    }
}
