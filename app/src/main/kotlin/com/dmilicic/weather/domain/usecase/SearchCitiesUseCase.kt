package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.util.runCatchingCancellable
import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {

    suspend operator fun invoke(query: String): Result<List<City>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return Result.success(emptyList())

        return runCatchingCancellable { cityRepository.searchCities(trimmed) }
    }

    private companion object {
        // The geocoding API doesn't return anything for single letters anyway
        const val MIN_QUERY_LENGTH = 2
    }
}
