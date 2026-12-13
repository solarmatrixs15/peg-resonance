package com.lilqupa2.duxtih.domain.repository

import com.lilqupa2.duxtih.domain.model.AppSettings

interface SettingsRepository {
    fun load(): AppSettings
    fun store(settings: AppSettings)
}
