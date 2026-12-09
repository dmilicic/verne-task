package com.dmilicic.weather.ui.preview

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.domain.model.HourlyForecast
import com.dmilicic.weather.domain.model.SavedCity
import com.dmilicic.weather.domain.model.WeatherCondition
import java.time.LocalDate
import java.time.LocalDateTime

object PreviewData {

    private val now = LocalDateTime.of(2026, 12, 7, 14, 0)

    val zagreb = City(
        id = 3186886,
        name = "Zagreb",
        region = "City of Zagreb",
        country = "Croatia",
        latitude = 45.81444,
        longitude = 15.97798,
    )

    val current = CurrentWeather(
        time = now,
        temperature = 6.4,
        apparentTemperature = 3.1,
        humidity = 78,
        windSpeed = 14.2,
        condition = WeatherCondition.PARTLY_CLOUDY,
        isDay = true,
    )

    val savedCities = listOf(
        SavedCity(zagreb, current),
        SavedCity(
            City(2643743, "London", "England", "United Kingdom", 51.50853, -0.12574),
            current.copy(temperature = 9.0, condition = WeatherCondition.RAIN),
        ),
        SavedCity(City(5128581, "New York", "New York", "United States", 40.71427, -74.00597), null),
    )

    val nightCurrent = current.copy(
        temperature = -1.2,
        apparentTemperature = -4.8,
        condition = WeatherCondition.CLEAR,
        isDay = false,
    )

    val searchResults = listOf(
        City(2988507, "Paris", "Île-de-France", "France", 48.85341, 2.3488),
        City(4717560, "Paris", "Texas", "United States", 33.66094, -95.55551),
        City(6942553, "Paris", "Ontario", "Canada", 43.2, -80.38333),
        City(4246659, "Paris", "Illinois", "United States", 39.61115, -87.69614),
    )

    val hourly = List(24) { hour ->
        HourlyForecast(
            time = now.plusHours(hour.toLong()),
            temperature = 6.0 - hour % 12 * 0.5,
            condition = if (hour < 6) WeatherCondition.PARTLY_CLOUDY else WeatherCondition.RAIN,
            precipitationProbability = if (hour < 6) 0 else 40 + hour,
            isDay = hour < 3,
        )
    }

    val daily = listOf(
        WeatherCondition.PARTLY_CLOUDY,
        WeatherCondition.RAIN,
        WeatherCondition.RAIN_SHOWERS,
        WeatherCondition.OVERCAST,
        WeatherCondition.SNOW,
        WeatherCondition.CLEAR,
        WeatherCondition.CLEAR,
    ).mapIndexed { day, condition ->
        DailyForecast(
            date = LocalDate.of(2026, 12, 7).plusDays(day.toLong()),
            condition = condition,
            minTemperature = -2.0 + day,
            maxTemperature = 7.0 + day * 1.5,
            precipitationProbability = listOf(5, 80, 60, 20, 70, 0, 0)[day],
        )
    }
}
