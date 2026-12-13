package com.lilqupa2.duxtih.domain.repository

import com.lilqupa2.duxtih.domain.model.ReplayStamp

interface ReplayRepository {
    fun load(): ReplayStamp?
    fun store(stamp: ReplayStamp)
}
