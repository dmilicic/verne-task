package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class ObserveStaleForecastsUseCaseTest {

    private val now = Instant.parse("2026-12-07T10:00:00Z")

    private val forecastRepository: ForecastRepository = mockk()

    @Test
    fun `leaves out forecasts updated less than an hour ago`() = runTest {
        every { forecastRepository.observeLastUpdatedByCity() } returns flowOf(
            mapOf(
                zagreb.id to now.minus(Duration.ofMinutes(59)),
                split.id to now.minus(Duration.ofHours(3)),
            ),
        )
        val observeStaleForecasts = ObserveStaleForecastsUseCase(forecastRepository, Clock.fixed(now, ZoneOffset.UTC))

        observeStaleForecasts().test {
            assertEquals(mapOf(split.id to Duration.ofHours(3)), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `notices a forecast going stale while the cache stays the same`() = runTest {
        every { forecastRepository.observeLastUpdatedByCity() } returns flowOf(mapOf(zagreb.id to now))
        val clock: Clock = mockk()
        every { clock.instant() } returnsMany listOf(now.plus(Duration.ofMinutes(59)), now.plus(Duration.ofMinutes(60)))
        val observeStaleForecasts = ObserveStaleForecastsUseCase(forecastRepository, clock)

        observeStaleForecasts().test {
            assertEquals(emptyMap<Long, Duration>(), awaitItem())
            assertEquals(mapOf(zagreb.id to Duration.ofHours(1)), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits the age for a single city only when its forecast is stale`() = runTest {
        every { forecastRepository.observeLastUpdatedByCity() } returns flowOf(
            mapOf(
                zagreb.id to now.minus(Duration.ofHours(2)),
                split.id to now,
            ),
        )
        val observeStaleForecasts = ObserveStaleForecastsUseCase(forecastRepository, Clock.fixed(now, ZoneOffset.UTC))

        observeStaleForecasts(zagreb.id).test {
            assertEquals(Duration.ofHours(2), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        observeStaleForecasts(split.id).test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
