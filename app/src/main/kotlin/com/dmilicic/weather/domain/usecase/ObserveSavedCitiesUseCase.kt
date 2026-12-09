package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.SavedCity
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ObserveSavedCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val forecastRepository: ForecastRepository,
    private val observeStaleForecasts: ObserveStaleForecastsUseCase,
) {

    operator fun invoke(): Flow<List<SavedCity>> = combine(
        cityRepository.observeCities(),
        forecastRepository.observeCurrentWeatherByCity(),
        observeStaleForecasts(),
    ) { cities, weatherByCity, staleForecasts ->
        cities.map { city -> SavedCity(city, weatherByCity[city.id], staleForecasts[city.id]) }
    }
}
