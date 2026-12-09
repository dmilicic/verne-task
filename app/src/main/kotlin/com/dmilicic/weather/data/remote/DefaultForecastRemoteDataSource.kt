package com.dmilicic.weather.data.remote

import com.dmilicic.weather.data.remote.api.ForecastApi
import com.dmilicic.weather.data.remote.mapper.toForecast
import com.dmilicic.weather.domain.model.Forecast
import java.time.Clock
import javax.inject.Inject

class DefaultForecastRemoteDataSource @Inject constructor(
    private val forecastApi: ForecastApi,
    private val clock: Clock,
) : ForecastRemoteDataSource {

    override suspend fun getForecast(latitude: Double, longitude: Double): Forecast =
        forecastApi.getForecast(latitude, longitude).toForecast(updatedAt = clock.instant())
}
