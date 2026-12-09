package com.dmilicic.weather.data.remote.mapper

import com.dmilicic.weather.data.remote.dto.CurrentDto
import com.dmilicic.weather.data.remote.dto.DailyDto
import com.dmilicic.weather.data.remote.dto.ForecastResponse
import com.dmilicic.weather.data.remote.dto.HourlyDto
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.model.HourlyForecast
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

fun ForecastResponse.toForecast(updatedAt: Instant) = Forecast(
    timeZone = ZoneId.of(timezone),
    current = current.toCurrentWeather(),
    hourly = hourly.toHourlyForecasts(),
    daily = daily.toDailyForecasts(),
    updatedAt = updatedAt,
)

private fun CurrentDto.toCurrentWeather() = CurrentWeather(
    time = LocalDateTime.parse(time),
    temperature = temperature,
    apparentTemperature = apparentTemperature,
    humidity = humidity,
    windSpeed = windSpeed,
    condition = weatherCode.toWeatherCondition(),
    isDay = isDay == 1,
)

// Values can be null at the far end of the range where a weather model has no data, those entries are skipped
private fun HourlyDto.toHourlyForecasts(): List<HourlyForecast> = time.indices.mapNotNull { i ->
    val temperature = temperature.getOrNull(i) ?: return@mapNotNull null
    val weatherCode = weatherCode.getOrNull(i) ?: return@mapNotNull null

    HourlyForecast(
        time = LocalDateTime.parse(time[i]),
        temperature = temperature,
        condition = weatherCode.toWeatherCondition(),
        precipitationProbability = precipitationProbability.getOrNull(i),
        isDay = isDay.getOrNull(i) != 0,
    )
}

private fun DailyDto.toDailyForecasts(): List<DailyForecast> = time.indices.mapNotNull { i ->
    val minTemperature = minTemperature.getOrNull(i) ?: return@mapNotNull null
    val maxTemperature = maxTemperature.getOrNull(i) ?: return@mapNotNull null
    val weatherCode = weatherCode.getOrNull(i) ?: return@mapNotNull null

    DailyForecast(
        date = LocalDate.parse(time[i]),
        condition = weatherCode.toWeatherCondition(),
        minTemperature = minTemperature,
        maxTemperature = maxTemperature,
        precipitationProbability = precipitationProbability.getOrNull(i),
    )
}
