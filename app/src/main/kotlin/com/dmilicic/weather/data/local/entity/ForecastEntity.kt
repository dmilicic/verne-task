package com.dmilicic.weather.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.dmilicic.weather.domain.model.WeatherCondition
import java.time.Instant
import java.time.LocalDateTime

@Entity(
    tableName = "forecasts",
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ForecastEntity(
    @PrimaryKey val cityId: Long,
    val timeZone: String,
    val updatedAt: Instant,
    val observedAt: LocalDateTime,
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
)
