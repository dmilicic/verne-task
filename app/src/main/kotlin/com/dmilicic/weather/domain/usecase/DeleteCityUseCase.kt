package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import javax.inject.Inject

class DeleteCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {

    // Cached forecasts are removed together with the city (cascading foreign key)
    suspend operator fun invoke(cityId: Long) = cityRepository.deleteCity(cityId)
}
