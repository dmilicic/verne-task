package com.dmilicic.weather.data.remote.api

import com.dmilicic.weather.data.remote.dto.ForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

private const val CURRENT_FIELDS =
    "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day"
private const val HOURLY_FIELDS = "temperature_2m,weather_code,precipitation_probability,is_day"
private const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max"

interface ForecastApi {

    // timezone=auto makes the API return times local to the requested location
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto",
    ): ForecastResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
    }
}
