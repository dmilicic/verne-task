package com.dmilicic.weather.domain.model

import kotlin.time.Duration

sealed interface AnalyticsEvent {

    data class ScreenView(val screen: AnalyticsScreen) : AnalyticsEvent

    /** Time from opening [screen] until its content is on screen and usable. */
    data class TimeToInteractive(val screen: AnalyticsScreen, val duration: Duration) : AnalyticsEvent

    /** [statusCode] is null when the request failed before any response came back, for example offline. */
    data class ApiResponse(val endpoint: ApiEndpoint, val statusCode: Int?, val duration: Duration) : AnalyticsEvent

    data class CityClick(val cityId: Long, val cityName: String, val source: CityClickSource) : AnalyticsEvent
}

enum class AnalyticsScreen { CITIES, FORECAST }

enum class ApiEndpoint { CITY_SEARCH, FORECAST }

enum class CityClickSource { SAVED_CITIES, SEARCH_RESULTS }
