package com.dmilicic.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.dmilicic.weather.data.local.entity.DailyForecastEntity
import com.dmilicic.weather.data.local.entity.ForecastEntity
import com.dmilicic.weather.data.local.entity.ForecastWithDetails
import com.dmilicic.weather.data.local.entity.HourlyForecastEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface ForecastDao {

    @Transaction
    @Query("SELECT * FROM forecasts WHERE cityId = :cityId")
    fun observeForecast(cityId: Long): Flow<ForecastWithDetails?>

    @Query("SELECT * FROM forecasts")
    fun observeForecasts(): Flow<List<ForecastEntity>>

    @Query("SELECT updatedAt FROM forecasts WHERE cityId = :cityId")
    suspend fun getUpdatedAt(cityId: Long): Instant?

    @Transaction
    suspend fun replaceForecast(
        forecast: ForecastEntity,
        hourly: List<HourlyForecastEntity>,
        daily: List<DailyForecastEntity>,
    ) {
        upsertForecast(forecast)
        deleteHourly(forecast.cityId)
        deleteDaily(forecast.cityId)
        insertHourly(hourly)
        insertDaily(daily)
    }

    @Upsert
    suspend fun upsertForecast(forecast: ForecastEntity)

    @Insert
    suspend fun insertHourly(hourly: List<HourlyForecastEntity>)

    @Insert
    suspend fun insertDaily(daily: List<DailyForecastEntity>)

    @Query("DELETE FROM hourly_forecasts WHERE cityId = :cityId")
    suspend fun deleteHourly(cityId: Long)

    @Query("DELETE FROM daily_forecasts WHERE cityId = :cityId")
    suspend fun deleteDaily(cityId: Long)
}
