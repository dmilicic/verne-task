package com.dmilicic.weather.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import com.dmilicic.weather.domain.model.WeatherCondition
import java.time.LocalDateTime

@Entity(
    tableName = "hourly_forecasts",
    primaryKeys = ["cityId", "time"],
    foreignKeys = [
        ForeignKey(
            entity = ForecastEntity::class,
            parentColumns = ["cityId"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class HourlyForecastEntity(
    val cityId: Long,
    val time: LocalDateTime,
    val temperature: Double,
    val condition: WeatherCondition,
    val precipitationProbability: Int?,
    val isDay: Boolean,
)
