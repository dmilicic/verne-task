package com.dmilicic.weather.data.repository

import app.cash.turbine.test
import com.dmilicic.weather.data.local.ForecastLocalDataSource
import com.dmilicic.weather.data.remote.ForecastRemoteDataSource
import com.dmilicic.weather.testing.forecast
import com.dmilicic.weather.testing.zagreb
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DefaultForecastRepositoryTest {

    private val remoteDataSource: ForecastRemoteDataSource = mockk()
    private val localDataSource: ForecastLocalDataSource = mockk(relaxUnitFun = true)
    private val repository = DefaultForecastRepository(remoteDataSource, localDataSource)

    @Test
    fun `refresh fetches the forecast for the city's location and caches it`() = runTest {
        val fetched = forecast()
        coEvery { remoteDataSource.getForecast(zagreb.latitude, zagreb.longitude) } returns fetched

        repository.refreshForecast(zagreb)

        coVerify { localDataSource.saveForecast(zagreb.id, fetched) }
    }

    @Test
    fun `failed refresh leaves the cache alone`() = runTest {
        coEvery { remoteDataSource.getForecast(any(), any()) } throws IOException("offline")

        val result = runCatching { repository.refreshForecast(zagreb) }

        assertTrue(result.exceptionOrNull() is IOException)
        coVerify(exactly = 0) { localDataSource.saveForecast(any(), any()) }
    }

    @Test
    fun `reads forecasts from the cache without going to the network`() = runTest {
        val cached = forecast()
        every { localDataSource.observeForecast(zagreb.id) } returns flowOf(cached)

        repository.observeForecast(zagreb.id).test {
            assertEquals(cached, awaitItem())
            awaitComplete()
        }
        coVerify(exactly = 0) { remoteDataSource.getForecast(any(), any()) }
    }
}
