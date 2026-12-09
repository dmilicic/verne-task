package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class RefreshAllForecastsUseCaseTest {

    private val now = Instant.parse("2026-12-07T10:00:00Z")

    private val cityRepository: CityRepository = mockk()
    private val forecastRepository: ForecastRepository = mockk(relaxUnitFun = true)

    private val refreshSavedForecasts = RefreshAllForecastsUseCase(
        cityRepository = cityRepository,
        refreshForecast = RefreshForecastUseCase(
            cityRepository = cityRepository,
            forecastRepository = forecastRepository,
            clock = Clock.fixed(now, ZoneOffset.UTC),
        ),
    )

    @Before
    fun setUp() {
        coEvery { cityRepository.getCities() } returns listOf(zagreb, split)
        coEvery { cityRepository.getCity(zagreb.id) } returns zagreb
        coEvery { cityRepository.getCity(split.id) } returns split
        coEvery { forecastRepository.getLastUpdated(any()) } returns null
    }

    @Test
    fun `refreshes the forecast of every saved city`() = runTest {
        val result = refreshSavedForecasts()

        assertTrue(result.isSuccess)
        coVerify { forecastRepository.refreshForecast(zagreb) }
        coVerify { forecastRepository.refreshForecast(split) }
    }

    @Test
    fun `keeps refreshing other cities when one of them fails`() = runTest {
        coEvery { forecastRepository.refreshForecast(zagreb) } throws IOException("timeout")

        val result = refreshSavedForecasts()

        assertTrue(result.exceptionOrNull() is IOException)
        coVerify { forecastRepository.refreshForecast(split) }
    }

    @Test
    fun `skips cities whose cached forecast is still fresh`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns now - Duration.ofMinutes(5)

        refreshSavedForecasts()

        coVerify(exactly = 0) { forecastRepository.refreshForecast(zagreb) }
        coVerify { forecastRepository.refreshForecast(split) }
    }

    @Test
    fun `force refreshes every city even when the cache is fresh`() = runTest {
        coEvery { forecastRepository.getLastUpdated(any()) } returns now - Duration.ofMinutes(5)

        val result = refreshSavedForecasts(force = true)

        assertTrue(result.isSuccess)
        coVerify { forecastRepository.refreshForecast(zagreb) }
        coVerify { forecastRepository.refreshForecast(split) }
    }

    @Test
    fun `succeeds when there are no saved cities`() = runTest {
        coEvery { cityRepository.getCities() } returns emptyList()

        val result = refreshSavedForecasts()

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { forecastRepository.refreshForecast(any()) }
    }
}
