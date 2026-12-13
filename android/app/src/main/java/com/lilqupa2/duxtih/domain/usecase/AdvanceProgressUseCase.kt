package com.lilqupa2.duxtih.domain.usecase

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.GridProgress
import com.lilqupa2.duxtih.domain.repository.ProgressRepository
import kotlin.math.max

class AdvanceProgressUseCase(private val progressRepository: ProgressRepository) {

    operator fun invoke(
        levelIndex: Int,
        score: Int,
        cleared: Boolean,
        exitsClaimed: Int
    ): GridProgress {
        val current = progressRepository.load()
        val best = current.bestPerGrid.toMutableList()
        while (best.size < GameConfig.TOTAL_GRIDS) best.add(0)
        if (levelIndex in best.indices) best[levelIndex] = max(best[levelIndex], score)
        val unlocked = if (cleared) {
            max(current.highestUnlocked, (levelIndex + 1).coerceAtMost(GameConfig.TOTAL_GRIDS - 1))
        } else {
            current.highestUnlocked
        }
        val updated = GridProgress(
            highestUnlocked = unlocked,
            bestPerGrid = best,
            totalExitsClaimed = current.totalExitsClaimed + exitsClaimed,
            bestScore = max(current.bestScore, score)
        )
        progressRepository.store(updated)
        return updated
    }
}
