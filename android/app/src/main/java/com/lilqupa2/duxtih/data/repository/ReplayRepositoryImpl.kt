package com.lilqupa2.duxtih.data.repository

import com.lilqupa2.duxtih.data.local.PegResonancePreferences
import com.lilqupa2.duxtih.domain.model.ReplayStamp
import com.lilqupa2.duxtih.domain.repository.ReplayRepository

class ReplayRepositoryImpl(
    private val preferences: PegResonancePreferences
) : ReplayRepository {

    override fun load(): ReplayStamp? {
        val raw = preferences.readString(PegResonancePreferences.KEY_STAMP) ?: return null
        val parts = raw.split(SEPARATOR).mapNotNull { it.toIntOrNull() }
        if (parts.size < 5) return null
        return ReplayStamp(parts[0], parts[1], parts[2], parts[3], parts[4])
    }

    override fun store(stamp: ReplayStamp) {
        val raw = listOf(
            stamp.levelIndex,
            stamp.attempt,
            stamp.phaseDeg,
            stamp.releaseTick,
            stamp.exitIndex
        ).joinToString(SEPARATOR)
        preferences.writeString(PegResonancePreferences.KEY_STAMP, raw)
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
