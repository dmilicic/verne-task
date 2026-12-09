package com.dmilicic.weather.testing

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.model.HourlyForecast
import com.dmilicic.weather.domain.model.WeatherCondition
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

val zagreb = City(
    id = 3186886,
    name = "Zagreb",
    region = "City of Zagreb",
    country = "Croatia",
    latitude = 45.81444,
    longitude = 15.97798,
)

val split = City(
    id = 3190261,
    name = "Split",
    region = "Split-Dalmatia",
    country = "Croatia",
    latitude = 43.50891,
    longitude = 16.43915,
)

fun currentWeather(temperature: Double = 4.0) = CurrentWeather(
    time = LocalDateTime.of(2026, 12, 7, 11, 0),
    temperature = temperature,
    apparentTemperature = temperature - 3,
    humidity = 80,
    windSpeed = 12.0,
    condition = WeatherCondition.OVERCAST,
    isDay = true,
)

fun hourlyForecast(time: LocalDateTime) = HourlyForecast(
    time = time,
    temperature = 4.0,
    condition = WeatherCondition.CLEAR,
    precipitationProbability = 0,
    isDay = true,
)

fun dailyForecast(date: LocalDate) = DailyForecast(
    date = date,
    condition = WeatherCondition.RAIN,
    minTemperature = 1.0,
    maxTemperature = 6.0,
    precipitationProbability = 60,
)

fun forecast(
    timeZone: ZoneId = ZoneId.of("Europe/Zagreb"),
    current: CurrentWeather = currentWeather(),
    hourly: List<HourlyForecast> = emptyList(),
    daily: List<DailyForecast> = emptyList(),
    updatedAt: Instant = Instant.parse("2026-12-07T10:00:00Z"),
) = Forecast(
    timeZone = timeZone,
    current = current,
    hourly = hourly,
    daily = daily,
    updatedAt = updatedAt,
)
