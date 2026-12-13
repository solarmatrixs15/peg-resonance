package com.lilqupa2.duxtih.core.di

import android.content.Context
import com.lilqupa2.duxtih.data.local.PegResonancePreferences
import com.lilqupa2.duxtih.data.repository.ProgressRepositoryImpl
import com.lilqupa2.duxtih.data.repository.ReplayRepositoryImpl
import com.lilqupa2.duxtih.data.repository.SettingsRepositoryImpl
import com.lilqupa2.duxtih.domain.repository.ProgressRepository
import com.lilqupa2.duxtih.domain.repository.ReplayRepository
import com.lilqupa2.duxtih.domain.repository.SettingsRepository
import com.lilqupa2.duxtih.domain.usecase.AdvanceProgressUseCase
import com.lilqupa2.duxtih.domain.usecase.GenerateGridUseCase
import com.lilqupa2.duxtih.domain.usecase.ProveGridSolvableUseCase
import com.lilqupa2.duxtih.domain.usecase.ScoreClaimUseCase
import com.lilqupa2.duxtih.domain.usecase.SimulateDropUseCase

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null
    private var replay: ReplayRepository? = null

    val simulateDrop = SimulateDropUseCase()
    val generateGrid = GenerateGridUseCase()
    val proveGridSolvable = ProveGridSolvableUseCase(simulateDrop)
    val scoreClaim = ScoreClaimUseCase()

    fun init(context: Context) {
        if (progress != null) return
        val preferences = PegResonancePreferences(context.applicationContext)
        progress = ProgressRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
        replay = ReplayRepositoryImpl(preferences)
    }

    val progressRepository: ProgressRepository
        get() = checkNotNull(progress)

    val settingsRepository: SettingsRepository
        get() = checkNotNull(settings)

    val replayRepository: ReplayRepository
        get() = checkNotNull(replay)

    val advanceProgress: AdvanceProgressUseCase
        get() = AdvanceProgressUseCase(progressRepository)
}
