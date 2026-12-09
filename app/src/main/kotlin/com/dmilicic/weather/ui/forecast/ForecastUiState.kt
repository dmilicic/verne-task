package com.dmilicic.weather.ui.forecast

import androidx.annotation.StringRes
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.domain.model.HourlyForecast
import java.time.Duration

data class ForecastUiState(
    val city: City? = null,
    val current: CurrentWeather? = null,
    val hourly: List<HourlyForecast> = emptyList(),
    val daily: List<DailyForecast> = emptyList(),
    val updatedAgo: Duration? = null,
    val isRefreshing: Boolean = false,
    @StringRes val errorMessage: Int? = null,
)
