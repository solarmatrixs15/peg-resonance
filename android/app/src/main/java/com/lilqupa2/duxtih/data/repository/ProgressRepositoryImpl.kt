package com.lilqupa2.duxtih.data.repository

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.data.local.PegResonancePreferences
import com.lilqupa2.duxtih.domain.model.GridProgress
import com.lilqupa2.duxtih.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val preferences: PegResonancePreferences
) : ProgressRepository {

    override fun load(): GridProgress {
        val raw = preferences.readString(PegResonancePreferences.KEY_BEST_PER_GRID).orEmpty()
        val parsed = raw.split(SEPARATOR).mapNotNull { it.toIntOrNull() }
        val best = MutableList(GameConfig.TOTAL_GRIDS) { index ->
            parsed.getOrElse(index) { 0 }
        }
        return GridProgress(
            highestUnlocked = preferences
                .readInt(PegResonancePreferences.KEY_HIGHEST_UNLOCKED, 0)
                .coerceIn(0, GameConfig.TOTAL_GRIDS - 1),
            bestPerGrid = best,
            totalExitsClaimed = preferences.readInt(PegResonancePreferences.KEY_EXITS_CLAIMED, 0),
            bestScore = preferences.readInt(PegResonancePreferences.KEY_BEST_SCORE, 0)
        )
    }

    override fun store(progress: GridProgress) {
        preferences.writeInt(PegResonancePreferences.KEY_HIGHEST_UNLOCKED, progress.highestUnlocked)
        preferences.writeInt(PegResonancePreferences.KEY_BEST_SCORE, progress.bestScore)
        preferences.writeInt(PegResonancePreferences.KEY_EXITS_CLAIMED, progress.totalExitsClaimed)
        preferences.writeString(
            PegResonancePreferences.KEY_BEST_PER_GRID,
            progress.bestPerGrid.joinToString(SEPARATOR)
        )
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
