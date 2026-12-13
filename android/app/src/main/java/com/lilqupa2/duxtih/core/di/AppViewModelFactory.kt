package com.lilqupa2.duxtih.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.lilqupa2.duxtih.presentation.app.AppViewModel
import com.lilqupa2.duxtih.presentation.game.GameViewModel
import com.lilqupa2.duxtih.presentation.gameover.GameOverViewModel
import com.lilqupa2.duxtih.presentation.levels.LevelSelectViewModel
import com.lilqupa2.duxtih.presentation.menu.MenuViewModel
import com.lilqupa2.duxtih.presentation.splash.SplashViewModel
import com.lilqupa2.duxtih.presentation.trace.TraceViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(
                    ServiceLocator.progressRepository,
                    ServiceLocator.settingsRepository,
                    ServiceLocator.replayRepository
                )

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    ServiceLocator.settingsRepository,
                    ServiceLocator.replayRepository,
                    ServiceLocator.generateGrid,
                    ServiceLocator.proveGridSolvable,
                    ServiceLocator.simulateDrop,
                    ServiceLocator.scoreClaim,
                    ServiceLocator.advanceProgress
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(ServiceLocator.progressRepository)

            modelClass.isAssignableFrom(TraceViewModel::class.java) ->
                TraceViewModel(
                    ServiceLocator.settingsRepository,
                    ServiceLocator.replayRepository,
                    ServiceLocator.generateGrid,
                    ServiceLocator.proveGridSolvable,
                    ServiceLocator.simulateDrop
                )

            modelClass.isAssignableFrom(LevelSelectViewModel::class.java) ->
                LevelSelectViewModel(ServiceLocator.progressRepository)

            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
