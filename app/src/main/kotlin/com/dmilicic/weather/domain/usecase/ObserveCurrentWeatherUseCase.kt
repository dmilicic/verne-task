package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.repository.ForecastRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCurrentWeatherUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository,
) {

    /** Current weather of every city with a cached forecast, by city id. */
    operator fun invoke(): Flow<Map<Long, CurrentWeather>> = forecastRepository.observeCurrentWeatherByCity()
}
