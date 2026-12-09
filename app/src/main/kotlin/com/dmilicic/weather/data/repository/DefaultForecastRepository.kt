package com.dmilicic.weather.data.repository

import com.dmilicic.weather.data.local.ForecastLocalDataSource
import com.dmilicic.weather.data.remote.ForecastRemoteDataSource
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.repository.ForecastRepository
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import javax.inject.Inject

class DefaultForecastRepository @Inject constructor(
    private val remoteDataSource: ForecastRemoteDataSource,
    private val localDataSource: ForecastLocalDataSource,
) : ForecastRepository {

    override fun observeForecast(cityId: Long): Flow<Forecast?> = localDataSource.observeForecast(cityId)

    override fun observeCurrentWeatherByCity(): Flow<Map<Long, CurrentWeather>> =
        localDataSource.observeCurrentWeatherByCity()

    override fun observeLastUpdatedByCity(): Flow<Map<Long, Instant>> = localDataSource.observeLastUpdatedByCity()

    override suspend fun getLastUpdated(cityId: Long): Instant? = localDataSource.getLastUpdated(cityId)

    override suspend fun refreshForecast(city: City) {
        val forecast = remoteDataSource.getForecast(city.latitude, city.longitude)
        localDataSource.saveForecast(city.id, forecast)
    }
}
