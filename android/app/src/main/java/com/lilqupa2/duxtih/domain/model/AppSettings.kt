package com.lilqupa2.duxtih.domain.model

import com.lilqupa2.duxtih.core.config.GameConfig

data class AppSettings(
    val phaseSnapStep: Int = GameConfig.SNAP_COARSE,
    val ghostTrajectory: Boolean = true,
    val replaySpeedIndex: Int = 2
) {
    val replayTickMultiplier: Int
        get() = when (replaySpeedIndex) {
            0 -> 4
            1 -> 2
            else -> 1
        }
}
