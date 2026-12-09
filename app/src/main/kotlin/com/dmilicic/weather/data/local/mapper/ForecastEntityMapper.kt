package com.dmilicic.weather.data.local.mapper

import com.dmilicic.weather.data.local.entity.DailyForecastEntity
import com.dmilicic.weather.data.local.entity.ForecastEntity
import com.dmilicic.weather.data.local.entity.ForecastWithDetails
import com.dmilicic.weather.data.local.entity.HourlyForecastEntity
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.model.HourlyForecast
import java.time.ZoneId

fun ForecastWithDetails.toForecast() = Forecast(
    timeZone = ZoneId.of(forecast.timeZone),
    current = forecast.toCurrentWeather(),
    // @Relation doesn't guarantee any order
    hourly = hourly.sortedBy { it.time }.map { it.toHourlyForecast() },
    daily = daily.sortedBy { it.date }.map { it.toDailyForecast() },
    updatedAt = forecast.updatedAt,
)

fun ForecastEntity.toCurrentWeather() = CurrentWeather(
    time = observedAt,
    temperature = temperature,
    apparentTemperature = apparentTemperature,
    humidity = humidity,
    windSpeed = windSpeed,
    condition = condition,
    isDay = isDay,
)

fun Forecast.toEntity(cityId: Long) = ForecastEntity(
    cityId = cityId,
    timeZone = timeZone.id,
    updatedAt = updatedAt,
    observedAt = current.time,
    temperature = current.temperature,
    apparentTemperature = current.apparentTemperature,
    humidity = current.humidity,
    windSpeed = current.windSpeed,
    condition = current.condition,
    isDay = current.isDay,
)

fun HourlyForecast.toEntity(cityId: Long) = HourlyForecastEntity(
    cityId = cityId,
    time = time,
    temperature = temperature,
    condition = condition,
    precipitationProbability = precipitationProbability,
    isDay = isDay,
)

fun DailyForecast.toEntity(cityId: Long) = DailyForecastEntity(
    cityId = cityId,
    date = date,
    condition = condition,
    minTemperature = minTemperature,
    maxTemperature = maxTemperature,
    precipitationProbability = precipitationProbability,
)

private fun HourlyForecastEntity.toHourlyForecast() = HourlyForecast(
    time = time,
    temperature = temperature,
    condition = condition,
    precipitationProbability = precipitationProbability,
    isDay = isDay,
)

private fun DailyForecastEntity.toDailyForecast() = DailyForecast(
    date = date,
    condition = condition,
    minTemperature = minTemperature,
    maxTemperature = maxTemperature,
    precipitationProbability = precipitationProbability,
)
