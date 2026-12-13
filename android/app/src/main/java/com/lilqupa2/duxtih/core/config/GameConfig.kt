package com.lilqupa2.duxtih.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val TICK_MS = 16L

    const val OSC_PERIOD_TICKS = 48
    const val COL_STAGGER = 2
    const val AMPLITUDE_DP = 9f

    const val GRAVITY = 0.58f
    const val AIR_DRAG = 0.995f
    const val RISING_KICK = 1.15f
    const val BOUNCE_RISING = 0.68f
    const val BOUNCE_FALLING = 0.30f
    const val BOUNCE_DAMPER = 0.10f
    const val DAMPER_DRAG = 0.4f
    const val WALL_BOUNCE = 0.55f
    const val MIN_SLIP = 1.45f
    const val VY_CAP = 7.5f
    const val VX_CAP = 4.5f
    const val CONTACT_COOLDOWN = 2
    const val QUIESCE_TICKS = 90

    const val MAX_DROP_TICKS = 180
    const val CHARGES = 5
    const val COLS = 9
    const val ROWS = 7
    const val EXITS = 10
    const val MARKED_EXITS = 3
    const val IDLE_RELEASE_MS = 20000L
    const val TOTAL_GRIDS = 12
    const val DRIFT_LIMIT = 2

    const val CELL = 35f
    const val ORB_R = 7f
    const val PEG_R = 6f
    const val BOARD_W = COLS * CELL
    const val FIRST_ROW_Y = 46f
    const val EXIT_TOP = FIRST_ROW_Y + (ROWS - 1) * CELL + 40f
    const val EXIT_H = 34f
    const val BOARD_H = EXIT_TOP + EXIT_H
    const val SLOT_W = BOARD_W / EXITS
    const val RELEASE_Y = 8f

    const val BASE_CLAIM = 500f
    const val HARMONIC_BONUS = 750
    const val CLEAR_BONUS = 1000
    const val CLEAR_CHARGE_BONUS = 200

    const val RESONANCE_STEP = 0.25f
    const val RESONANCE_PENALTY = 0.15f
    const val RESONANCE_MIN = 0.5f
    const val RESONANCE_MAX = 3.0f

    const val SNAP_COARSE = 15
    const val SNAP_FINE = 5
    const val SNAP_FREE = 1

    const val SOLVE_PHASE_STEP = 15
    const val MAX_GRID_ATTEMPTS = 20
    const val TRAIL_SAMPLES = 9
}
