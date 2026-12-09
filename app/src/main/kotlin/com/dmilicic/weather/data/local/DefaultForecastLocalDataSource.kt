package com.dmilicic.weather.data.local

import com.dmilicic.weather.data.local.dao.ForecastDao
import com.dmilicic.weather.data.local.mapper.toCurrentWeather
import com.dmilicic.weather.data.local.mapper.toEntity
import com.dmilicic.weather.data.local.mapper.toForecast
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.Forecast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

class DefaultForecastLocalDataSource @Inject constructor(
    private val forecastDao: ForecastDao,
) : ForecastLocalDataSource {

    override fun observeForecast(cityId: Long): Flow<Forecast?> =
        forecastDao.observeForecast(cityId).map { it?.toForecast() }

    override fun observeCurrentWeatherByCity(): Flow<Map<Long, CurrentWeather>> =
        forecastDao.observeForecasts().map { forecasts ->
            forecasts.associate { it.cityId to it.toCurrentWeather() }
        }

    override fun observeLastUpdatedByCity(): Flow<Map<Long, Instant>> =
        forecastDao.observeForecasts().map { forecasts ->
            forecasts.associate { it.cityId to it.updatedAt }
        }

    override suspend fun getLastUpdated(cityId: Long): Instant? =
        forecastDao.getUpdatedAt(cityId)

    override suspend fun saveForecast(cityId: Long, forecast: Forecast) {
        forecastDao.replaceForecast(
            forecast = forecast.toEntity(cityId),
            hourly = forecast.hourly.map { it.toEntity(cityId) },
            daily = forecast.daily.map { it.toEntity(cityId) },
        )
    }
}
