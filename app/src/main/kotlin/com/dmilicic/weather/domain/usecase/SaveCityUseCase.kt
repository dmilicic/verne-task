package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.repository.CityRepository
import javax.inject.Inject

class SaveCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {

    suspend operator fun invoke(city: City) = cityRepository.saveCity(city)
}
