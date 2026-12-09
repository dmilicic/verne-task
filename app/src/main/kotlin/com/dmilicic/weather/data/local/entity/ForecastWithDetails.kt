package com.dmilicic.weather.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ForecastWithDetails(
    @Embedded val forecast: ForecastEntity,
    @Relation(parentColumn = "cityId", entityColumn = "cityId")
    val hourly: List<HourlyForecastEntity>,
    @Relation(parentColumn = "cityId", entityColumn = "cityId")
    val daily: List<DailyForecastEntity>,
)
