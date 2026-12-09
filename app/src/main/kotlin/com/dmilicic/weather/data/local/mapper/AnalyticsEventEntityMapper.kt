package com.dmilicic.weather.data.local.mapper

import com.dmilicic.weather.data.local.entity.AnalyticsEventEntity
import com.dmilicic.weather.data.local.entity.AnalyticsEventType
import com.dmilicic.weather.domain.model.AnalyticsEvent
import java.time.Instant

fun AnalyticsEvent.toEntity(timestamp: Instant): AnalyticsEventEntity = when (this) {
    is AnalyticsEvent.ScreenView -> AnalyticsEventEntity(
        type = AnalyticsEventType.SCREEN_VIEW,
        timestamp = timestamp,
        screen = screen,
    )
    is AnalyticsEvent.TimeToInteractive -> AnalyticsEventEntity(
        type = AnalyticsEventType.TIME_TO_INTERACTIVE,
        timestamp = timestamp,
        screen = screen,
        durationMs = duration.inWholeMilliseconds,
    )
    is AnalyticsEvent.ApiResponse -> AnalyticsEventEntity(
        type = AnalyticsEventType.API_RESPONSE,
        timestamp = timestamp,
        endpoint = endpoint,
        statusCode = statusCode,
        durationMs = duration.inWholeMilliseconds,
    )
    is AnalyticsEvent.CityClick -> AnalyticsEventEntity(
        type = AnalyticsEventType.CITY_CLICK,
        timestamp = timestamp,
        cityId = cityId,
        cityName = cityName,
        clickSource = source,
    )
}
