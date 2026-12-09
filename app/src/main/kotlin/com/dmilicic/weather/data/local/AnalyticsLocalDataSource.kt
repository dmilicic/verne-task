package com.dmilicic.weather.data.local

import com.dmilicic.weather.domain.model.AnalyticsEvent
import java.time.Instant

interface AnalyticsLocalDataSource {
    suspend fun saveEvent(event: AnalyticsEvent, timestamp: Instant)
}
