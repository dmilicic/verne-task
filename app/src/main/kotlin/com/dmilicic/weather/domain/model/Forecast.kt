package com.dmilicic.weather.domain.model

import java.time.Instant
import java.time.ZoneId

/**
 * Times in [current], [hourly] and [daily] are local to the city, [timeZone] tells which zone that is.
 */
data class Forecast(
    val timeZone: ZoneId,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val updatedAt: Instant,
)
