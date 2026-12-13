package com.lilqupa2.duxtih.presentation.trace

import com.lilqupa2.duxtih.domain.model.AppSettings
import com.lilqupa2.duxtih.domain.model.Frame
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.Trajectory

data class TraceUiState(
    val loading: Boolean = true,
    val hasReplay: Boolean = false,
    val grid: PegGrid? = null,
    val trajectory: Trajectory? = null,
    val frameIndex: Int = 0,
    val playing: Boolean = false,
    val levelIndex: Int = 0,
    val phaseDeg: Int = 0,
    val releaseTick: Int = 0,
    val phaseTicks: Int = 0,
    val settings: AppSettings = AppSettings()
) {
    val frames: List<Frame>
        get() = trajectory?.frames ?: emptyList()

    val currentFrame: Frame?
        get() = frames.getOrNull(frameIndex)

    val lastIndex: Int
        get() = (frames.size - 1).coerceAtLeast(0)
}
