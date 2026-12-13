package com.lilqupa2.duxtih.domain.usecase

import com.lilqupa2.duxtih.core.config.GameConfig
import kotlin.math.roundToInt

class ScoreClaimUseCase {

    operator fun invoke(resonance: Float): Int =
        (GameConfig.BASE_CLAIM * resonance).roundToInt()

    fun harmonicBonus(claimOrder: List<Int>): Int {
        if (claimOrder.size < GameConfig.MARKED_EXITS) return 0
        val ascending = claimOrder.zipWithNext().all { it.first < it.second }
        return if (ascending) GameConfig.HARMONIC_BONUS else 0
    }

    fun clearBonus(chargesLeft: Int): Int =
        GameConfig.CLEAR_BONUS + GameConfig.CLEAR_CHARGE_BONUS * chargesLeft
}
