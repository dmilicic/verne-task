package com.dmilicic.weather.data.local

import com.dmilicic.weather.data.local.dao.AnalyticsDao
import com.dmilicic.weather.data.local.mapper.toEntity
import com.dmilicic.weather.domain.model.AnalyticsEvent
import java.time.Instant
import javax.inject.Inject

class DefaultAnalyticsLocalDataSource @Inject constructor(
    private val analyticsDao: AnalyticsDao,
) : AnalyticsLocalDataSource {

    override suspend fun saveEvent(event: AnalyticsEvent, timestamp: Instant) {
        analyticsDao.insert(event.toEntity(timestamp))
    }
}
