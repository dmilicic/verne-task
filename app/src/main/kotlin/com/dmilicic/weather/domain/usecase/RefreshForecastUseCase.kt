package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.domain.util.runCatchingCancellable
import java.time.Clock
import java.time.Duration
import javax.inject.Inject

class RefreshForecastUseCase @Inject constructor(
    private val cityRepository: CityRepository,
    private val forecastRepository: ForecastRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke(cityId: Long, force: Boolean = false): Result<Unit> = runCatchingCancellable {
        if (!force && isFresh(cityId)) return@runCatchingCancellable

        val city = checkNotNull(cityRepository.getCity(cityId)) { "City $cityId is not saved" }
        forecastRepository.refreshForecast(city)
    }

    private suspend fun isFresh(cityId: Long): Boolean {
        val lastUpdated = forecastRepository.getLastUpdated(cityId) ?: return false
        return Duration.between(lastUpdated, clock.instant()) < MAX_AGE
    }

    private companion object {
        // Open-Meteo updates current conditions every 15 minutes
        val MAX_AGE: Duration = Duration.ofMinutes(15)
    }
}
