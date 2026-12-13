package com.lilqupa2.duxtih.domain.model

data class GridProgress(
    val highestUnlocked: Int,
    val bestPerGrid: List<Int>,
    val totalExitsClaimed: Int,
    val bestScore: Int
) {
    val gridsCleared: Int
        get() = bestPerGrid.count { it > 0 }
}
