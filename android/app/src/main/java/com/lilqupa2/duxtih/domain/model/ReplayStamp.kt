package com.lilqupa2.duxtih.domain.model

data class ReplayStamp(
    val levelIndex: Int,
    val attempt: Int,
    val phaseDeg: Int,
    val releaseTick: Int,
    val exitIndex: Int
)
