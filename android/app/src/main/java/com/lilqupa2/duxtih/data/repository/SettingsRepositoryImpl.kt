package com.lilqupa2.duxtih.data.repository

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.data.local.PegResonancePreferences
import com.lilqupa2.duxtih.domain.model.AppSettings
import com.lilqupa2.duxtih.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: PegResonancePreferences
) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        phaseSnapStep = preferences.readInt(
            PegResonancePreferences.KEY_SNAP_STEP,
            GameConfig.SNAP_COARSE
        ),
        ghostTrajectory = preferences.readBoolean(PegResonancePreferences.KEY_GHOST, true),
        replaySpeedIndex = preferences.readInt(PegResonancePreferences.KEY_REPLAY_SPEED, 2)
    )

    override fun store(settings: AppSettings) {
        preferences.writeInt(PegResonancePreferences.KEY_SNAP_STEP, settings.phaseSnapStep)
        preferences.writeBoolean(PegResonancePreferences.KEY_GHOST, settings.ghostTrajectory)
        preferences.writeInt(PegResonancePreferences.KEY_REPLAY_SPEED, settings.replaySpeedIndex)
    }
}
