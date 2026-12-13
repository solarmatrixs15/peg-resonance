package com.lilqupa2.duxtih.data.local

import android.content.Context
import android.content.SharedPreferences

class PegResonancePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String): String? = prefs.getString(key, null)

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    companion object {
        private const val STORE = "peg_resonance_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_HIGHEST_UNLOCKED = "highest_unlocked"
        const val KEY_BEST_PER_GRID = "best_per_grid"
        const val KEY_EXITS_CLAIMED = "exits_claimed"
        const val KEY_SNAP_STEP = "snap_step"
        const val KEY_GHOST = "ghost_trajectory"
        const val KEY_REPLAY_SPEED = "replay_speed"
        const val KEY_STAMP = "replay_stamp"
    }
}
