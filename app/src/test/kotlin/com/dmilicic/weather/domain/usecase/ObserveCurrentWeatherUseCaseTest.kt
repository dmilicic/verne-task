package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.testing.currentWeather
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveCurrentWeatherUseCaseTest {

    private val forecastRepository: ForecastRepository = mockk()
    private val observeCurrentWeather = ObserveCurrentWeatherUseCase(forecastRepository)

    @Test
    fun `emits the cached current weather by city id`() = runTest {
        val weatherByCity = mapOf(zagreb.id to currentWeather(temperature = 4.0))
        every { forecastRepository.observeCurrentWeatherByCity() } returns flowOf(weatherByCity)

        observeCurrentWeather().test {
            assertEquals(weatherByCity, awaitItem())
            awaitComplete()
        }
    }
}
