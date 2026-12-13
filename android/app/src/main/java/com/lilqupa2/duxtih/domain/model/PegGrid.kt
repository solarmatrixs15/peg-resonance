package com.lilqupa2.duxtih.domain.model

data class PegGrid(
    val levelIndex: Int,
    val seed: Int,
    val attempt: Int,
    val pegs: List<Peg>,
    val exits: List<ExitSlot>,
    val markedExits: List<Int>,
    val isFallback: Boolean
)
