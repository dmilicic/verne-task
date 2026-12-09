package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.ForecastRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

class ObserveStaleForecastsUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val clock: Clock,
) {

    /** How long ago each stale forecast was downloaded, by city id. Fresh forecasts are left out. */
    operator fun invoke(): Flow<Map<Long, Duration>> =
        // Checked again every minute, because a forecast goes stale without anything in the cache changing
        combine(forecastRepository.observeLastUpdatedByCity(), everyMinute()) { lastUpdatedByCity, _ ->
            val now = clock.instant()
            lastUpdatedByCity
                .mapValues { Duration.between(it.value, now) }
                .filterValues { it >= STALE_AFTER }
        }.distinctUntilChanged()

    /** How long ago the city's forecast was downloaded once it's stale, null while it's fresh or not cached. */
    operator fun invoke(cityId: Long): Flow<Duration?> =
        invoke().map { it[cityId] }.distinctUntilChanged()

    private fun everyMinute(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(1.minutes)
        }
    }

    private companion object {
        // Forecasts are refreshed every 15 minutes, an hour leaves room for a late sync before we warn about it
        val STALE_AFTER: Duration = Duration.ofHours(1)
    }
}
