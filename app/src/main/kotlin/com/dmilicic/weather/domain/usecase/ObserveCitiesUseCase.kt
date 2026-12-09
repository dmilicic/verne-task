package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {

    operator fun invoke(): Flow<List<City>> = cityRepository.observeCities()
}
