package com.lilqupa2.duxtih.domain.model

import com.lilqupa2.duxtih.core.config.GameConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object PegOscillator {

    fun phaseTicksOf(phaseDeg: Int): Int =
        (phaseDeg / 360f * GameConfig.OSC_PERIOD_TICKS).roundToInt()

    private fun argument(col: Int, tick: Int, phaseTicks: Int): Double {
        val advance = tick + phaseTicks + col * GameConfig.COL_STAGGER
        return 2.0 * PI * advance.toDouble() / GameConfig.OSC_PERIOD_TICKS
    }

    fun pegY(peg: Peg, tick: Int, phaseTicks: Int): Float =
        peg.baseY - GameConfig.AMPLITUDE_DP * sin(argument(peg.col, tick, phaseTicks)).toFloat()

    fun pegVelocityY(peg: Peg, tick: Int, phaseTicks: Int): Float {
        val omega = 2.0 * PI / GameConfig.OSC_PERIOD_TICKS
        return (-GameConfig.AMPLITUDE_DP * omega * cos(argument(peg.col, tick, phaseTicks))).toFloat()
    }

    fun isRising(peg: Peg, tick: Int, phaseTicks: Int): Boolean =
        cos(argument(peg.col, tick, phaseTicks)) > 0.0
}
