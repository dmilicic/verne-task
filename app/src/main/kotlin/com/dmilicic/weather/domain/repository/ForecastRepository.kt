package com.dmilicic.weather.domain.repository

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.Forecast
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/**
 * Forecasts are always read from the cache, [refreshForecast] is the only call that goes to the network.
 */
interface ForecastRepository {
    fun observeForecast(cityId: Long): Flow<Forecast?>
    fun observeCurrentWeatherByCity(): Flow<Map<Long, CurrentWeather>>
    fun observeLastUpdatedByCity(): Flow<Map<Long, Instant>>
    suspend fun getLastUpdated(cityId: Long): Instant?
    suspend fun refreshForecast(city: City)
}
