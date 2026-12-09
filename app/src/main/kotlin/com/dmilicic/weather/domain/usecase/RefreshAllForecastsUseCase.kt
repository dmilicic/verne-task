package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class RefreshAllForecastsUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val refreshForecast: RefreshForecastUseCase,
) {

    suspend operator fun invoke(force: Boolean = false): Result<Unit> = coroutineScope {
        cityRepository.getCities()
            .map { city -> async { refreshForecast(city.id, force) } }
            .awaitAll()
            .firstOrNull { it.isFailure }
            ?: Result.success(Unit)
    }
}
