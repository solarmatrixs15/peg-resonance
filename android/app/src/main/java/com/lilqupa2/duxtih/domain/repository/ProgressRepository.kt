package com.lilqupa2.duxtih.domain.repository

import com.lilqupa2.duxtih.domain.model.GridProgress

interface ProgressRepository {
    fun load(): GridProgress
    fun store(progress: GridProgress)
}
