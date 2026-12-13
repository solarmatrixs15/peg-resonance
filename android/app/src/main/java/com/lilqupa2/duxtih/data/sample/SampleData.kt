package com.lilqupa2.duxtih.data.sample

import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.LevelDefinition

object SampleData {

    val grids: List<LevelDefinition> = listOf(
        LevelDefinition(0, R.string.grid_calibration, 1, 0),
        LevelDefinition(1, R.string.grid_standing_wave, 1, 0),
        LevelDefinition(2, R.string.grid_node_drift, 1, 0),
        LevelDefinition(3, R.string.grid_quarter_beat, 1, 0),
        LevelDefinition(4, R.string.grid_harmonic_cascade, 3, 1),
        LevelDefinition(5, R.string.grid_phase_mirror, 3, 1),
        LevelDefinition(6, R.string.grid_damped_array, 3, 1),
        LevelDefinition(7, R.string.grid_split_crest, 3, 1),
        LevelDefinition(8, R.string.grid_narrow_band, 5, 2),
        LevelDefinition(9, R.string.grid_twin_gates, 5, 2),
        LevelDefinition(10, R.string.grid_null_point, 5, 2),
        LevelDefinition(11, R.string.grid_full_resonance, 5, 2)
    )

    fun definition(levelIndex: Int): LevelDefinition =
        grids.getOrElse(levelIndex.coerceIn(0, GameConfig.TOTAL_GRIDS - 1)) { grids.first() }
}
