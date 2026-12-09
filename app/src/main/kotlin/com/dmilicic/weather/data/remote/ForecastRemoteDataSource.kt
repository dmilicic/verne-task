package com.dmilicic.weather.data.remote

import com.dmilicic.weather.domain.model.Forecast

interface ForecastRemoteDataSource {
    suspend fun getForecast(latitude: Double, longitude: Double): Forecast
}
