package com.lilqupa2.duxtih.domain.model

enum class Verdict { RESONANCE_LOCKED, CHARGE_DEPLETED, PHASE_DRIFT }

data class RunResult(
    val levelIndex: Int,
    val verdict: Verdict,
    val score: Int,
    val harmonicBonus: Int,
    val clearBonus: Int,
    val claimedExits: List<Int>,
    val markedExits: List<Int>,
    val peakResonance: Float,
    val chargesLeft: Int,
    val bestScore: Int,
    val unlockedNext: Boolean
)
