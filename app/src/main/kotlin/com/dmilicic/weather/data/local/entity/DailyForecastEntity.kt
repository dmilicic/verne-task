package com.dmilicic.weather.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import com.dmilicic.weather.domain.model.WeatherCondition
import java.time.LocalDate

@Entity(
    tableName = "daily_forecasts",
    primaryKeys = ["cityId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = ForecastEntity::class,
            parentColumns = ["cityId"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DailyForecastEntity(
    val cityId: Long,
    val date: LocalDate,
    val condition: WeatherCondition,
    val minTemperature: Double,
    val maxTemperature: Double,
    val precipitationProbability: Int?,
)
