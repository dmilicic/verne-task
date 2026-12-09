package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {

    operator fun invoke(cityId: Long): Flow<City?> = cityRepository.observeCity(cityId)
}
