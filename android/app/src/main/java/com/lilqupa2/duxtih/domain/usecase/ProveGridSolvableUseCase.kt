package com.lilqupa2.duxtih.domain.usecase

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.PegOscillator

class ProveGridSolvableUseCase(private val simulateDrop: SimulateDropUseCase) {

    operator fun invoke(grid: PegGrid): Boolean = solvingPhaseDeg(grid) >= 0

    fun solvingPhaseDeg(grid: PegGrid): Int {
        if (grid.markedExits.size < GameConfig.MARKED_EXITS) return -1
        var degrees = 0
        while (degrees < 360) {
            val phaseTicks = PegOscillator.phaseTicksOf(degrees)
            val reached = HashSet<Int>()
            for (releaseTick in 0 until GameConfig.OSC_PERIOD_TICKS) {
                val exit = simulateDrop.exitIndexOf(grid, phaseTicks, releaseTick)
                if (grid.markedExits.contains(exit)) reached.add(exit)
                if (reached.size >= GameConfig.MARKED_EXITS) return degrees
            }
            degrees += GameConfig.SOLVE_PHASE_STEP
        }
        return -1
    }
}
