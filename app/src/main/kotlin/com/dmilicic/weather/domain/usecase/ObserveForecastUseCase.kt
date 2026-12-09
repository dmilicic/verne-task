package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.repository.ForecastRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class ObserveForecastUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val clock: Clock,
) {

    /**
     * The cached forecast from the current hour and today onwards, with the next 24 hours of the hourly forecast.
     * "Now" is the city's local time, not the device's.
     */
    operator fun invoke(cityId: Long): Flow<Forecast?> =
        forecastRepository.observeForecast(cityId)
            .map { it?.withoutPast() }
            .distinctUntilChanged()

    private fun Forecast.withoutPast(): Forecast {
        val now = LocalDateTime.now(clock.withZone(timeZone))
        val currentHour = now.truncatedTo(ChronoUnit.HOURS)
        return copy(
            hourly = hourly.filterNot { it.time.isBefore(currentHour) }.take(HOURS),
            daily = daily.filterNot { it.date.isBefore(now.toLocalDate()) },
        )
    }

    private companion object {
        const val HOURS = 24
    }
}
