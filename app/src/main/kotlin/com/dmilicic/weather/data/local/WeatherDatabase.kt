package com.dmilicic.weather.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dmilicic.weather.data.local.dao.AnalyticsDao
import com.dmilicic.weather.data.local.dao.CityDao
import com.dmilicic.weather.data.local.dao.ForecastDao
import com.dmilicic.weather.data.local.entity.AnalyticsEventEntity
import com.dmilicic.weather.data.local.entity.CityEntity
import com.dmilicic.weather.data.local.entity.DailyForecastEntity
import com.dmilicic.weather.data.local.entity.ForecastEntity
import com.dmilicic.weather.data.local.entity.HourlyForecastEntity

@Database(
    entities = [
        CityEntity::class,
        ForecastEntity::class,
        HourlyForecastEntity::class,
        DailyForecastEntity::class,
        AnalyticsEventEntity::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(Converters::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun forecastDao(): ForecastDao
    abstract fun analyticsDao(): AnalyticsDao
}
