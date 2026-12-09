package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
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

class RefreshForecastUseCaseTest {

    private val now = Instant.parse("2026-12-07T10:00:00Z")

    private val cityRepository: CityRepository = mockk()
    private val forecastRepository: ForecastRepository = mockk(relaxUnitFun = true)

    private val refreshForecast = RefreshForecastUseCase(
        cityRepository = cityRepository,
        forecastRepository = forecastRepository,
        clock = Clock.fixed(now, ZoneOffset.UTC),
    )

    @Before
    fun setUp() {
        coEvery { cityRepository.getCity(zagreb.id) } returns zagreb
    }

    @Test
    fun `refreshes the forecast when nothing is cached yet`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns null

        val result = refreshForecast(zagreb.id)

        assertTrue(result.isSuccess)
        coVerify { forecastRepository.refreshForecast(zagreb) }
    }

    @Test
    fun `refreshes the forecast when the cached one is stale`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns now - Duration.ofMinutes(30)

        refreshForecast(zagreb.id)

        coVerify { forecastRepository.refreshForecast(zagreb) }
    }

    @Test
    fun `keeps a fresh cached forecast without hitting the network`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns now - Duration.ofMinutes(5)

        val result = refreshForecast(zagreb.id)

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { forecastRepository.refreshForecast(any()) }
    }

    @Test
    fun `force refresh ignores a fresh cache`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns now - Duration.ofMinutes(5)

        refreshForecast(zagreb.id, force = true)

        coVerify { forecastRepository.refreshForecast(zagreb) }
    }

    @Test
    fun `returns failure when the refresh fails`() = runTest {
        coEvery { forecastRepository.getLastUpdated(zagreb.id) } returns null
        coEvery { forecastRepository.refreshForecast(zagreb) } throws IOException("offline")

        val result = refreshForecast(zagreb.id)

        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `returns failure for a city that isn't saved`() = runTest {
        coEvery { forecastRepository.getLastUpdated(42) } returns null
        coEvery { cityRepository.getCity(42) } returns null

        val result = refreshForecast(42)

        assertTrue(result.exceptionOrNull() is IllegalStateException)
        coVerify(exactly = 0) { forecastRepository.refreshForecast(any()) }
    }
}
