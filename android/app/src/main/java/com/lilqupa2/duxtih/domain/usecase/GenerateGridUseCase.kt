package com.lilqupa2.duxtih.domain.usecase

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.ExitSlot
import com.lilqupa2.duxtih.domain.model.Peg
import com.lilqupa2.duxtih.domain.model.PegGrid
import kotlin.random.Random

class GenerateGridUseCase {

    operator fun invoke(levelIndex: Int, attempt: Int, damperCount: Int, band: Int): PegGrid {
        val seed = levelIndex * 7919 xor (attempt * 104729)
        val random = Random(seed)
        val marked = markedExits(random, band)
        val pegs = pegField(random, damperCount)
        val exits = (0 until GameConfig.EXITS).map { ExitSlot(it, marked.contains(it)) }
        return PegGrid(levelIndex, seed, attempt, pegs, exits, marked, false)
    }

    fun fallback(levelIndex: Int): PegGrid {
        val marked = listOf(1, 5, 9)
        val pegs = pegField(Random(7919), 1)
        val exits = (0 until GameConfig.EXITS).map { ExitSlot(it, marked.contains(it)) }
        return PegGrid(levelIndex, 7919, 0, pegs, exits, marked, true)
    }

    private fun pegField(random: Random, damperCount: Int): List<Peg> {
        val pegs = ArrayList<Peg>()
        for (row in 0 until GameConfig.ROWS) {
            val even = row % 2 == 0
            val count = if (even) GameConfig.COLS else GameConfig.COLS - 1
            val offset = if (even) GameConfig.CELL / 2f else GameConfig.CELL
            val jitter = random.nextFloat() * 2f - 1f
            for (col in 0 until count) {
                pegs.add(
                    Peg(
                        col = col,
                        row = row,
                        baseX = offset + col * GameConfig.CELL + (random.nextFloat() * 3f - 1.5f),
                        baseY = GameConfig.FIRST_ROW_Y + row * GameConfig.CELL + jitter,
                        isDamper = false
                    )
                )
            }
        }
        val eligible = pegs.indices
            .filter { pegs[it].row in 1 until GameConfig.ROWS - 1 }
            .toMutableList()
        var placed = 0
        while (placed < damperCount && eligible.isNotEmpty()) {
            val pick = eligible.removeAt(random.nextInt(eligible.size))
            pegs[pick] = pegs[pick].copy(isDamper = true)
            placed++
        }
        return pegs
    }

    private fun markedExits(random: Random, band: Int): List<Int> {
        val picks = when (band) {
            0 -> listOf(
                random.nextInt(0, 3),
                random.nextInt(4, 6),
                random.nextInt(7, GameConfig.EXITS)
            )
            1 -> {
                val start = random.nextInt(1, 6)
                listOf(start, start + 2, start + 4)
            }
            else -> {
                val pair = random.nextInt(0, GameConfig.EXITS - 1)
                val third = (pair + 5 + random.nextInt(0, 3)) % GameConfig.EXITS
                listOf(pair, pair + 1, third)
            }
        }
        val unique = picks.map { it.coerceIn(0, GameConfig.EXITS - 1) }.distinct().toMutableList()
        var filler = 0
        while (unique.size < GameConfig.MARKED_EXITS && filler < GameConfig.EXITS) {
            if (!unique.contains(filler)) unique.add(filler)
            filler++
        }
        return unique.sorted()
    }
}
