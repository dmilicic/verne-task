package com.dmilicic.weather.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.model.ApiEndpoint
import com.dmilicic.weather.domain.model.CityClickSource
import java.time.Instant

// One table for every event type, columns that don't apply to an event stay null.
// Keeps it easy to query, e.g. the average response time per endpoint.
@Entity(tableName = "analytics_events")
data class AnalyticsEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: AnalyticsEventType,
    val timestamp: Instant,
    val screen: AnalyticsScreen? = null,
    val durationMs: Long? = null,
    val endpoint: ApiEndpoint? = null,
    val statusCode: Int? = null,
    val cityId: Long? = null,
    val cityName: String? = null,
    val clickSource: CityClickSource? = null,
)

enum class AnalyticsEventType { SCREEN_VIEW, TIME_TO_INTERACTIVE, API_RESPONSE, CITY_CLICK }
