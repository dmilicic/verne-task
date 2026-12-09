package com.dmilicic.weather.domain.model

import java.time.LocalDate

data class DailyForecast(
    val date: LocalDate,
    val condition: WeatherCondition,
    val minTemperature: Double,
    val maxTemperature: Double,
    val precipitationProbability: Int?,
)
