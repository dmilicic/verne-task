package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.SavedCity
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.testing.currentWeather
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Duration

class ObserveSavedCitiesUseCaseTest {

    private val cityRepository: CityRepository = mockk()
    private val forecastRepository: ForecastRepository = mockk()
    private val observeStaleForecasts: ObserveStaleForecastsUseCase = mockk()
    private val observeSavedCities = ObserveSavedCitiesUseCase(cityRepository, forecastRepository, observeStaleForecasts)

    @Before
    fun setUp() {
        every { observeStaleForecasts() } returns flowOf(emptyMap())
    }

    @Test
    fun `pairs each city with its cached weather`() = runTest {
        val zagrebWeather = currentWeather(temperature = 4.0)
        every { cityRepository.observeCities() } returns flowOf(listOf(zagreb, split))
        every { forecastRepository.observeCurrentWeatherByCity() } returns flowOf(mapOf(zagreb.id to zagrebWeather))

        observeSavedCities().test {
            assertEquals(
                listOf(SavedCity(zagreb, zagrebWeather), SavedCity(split, null)),
                awaitItem(),
            )
            awaitComplete()
        }
    }

    @Test
    fun `emits again when new weather is cached`() = runTest {
        val weatherByCity = MutableStateFlow<Map<Long, CurrentWeather>>(emptyMap())
        every { cityRepository.observeCities() } returns flowOf(listOf(zagreb))
        every { forecastRepository.observeCurrentWeatherByCity() } returns weatherByCity

        observeSavedCities().test {
            assertEquals(listOf(SavedCity(zagreb, null)), awaitItem())

            val weather = currentWeather(temperature = 7.0)
            weatherByCity.value = mapOf(zagreb.id to weather)

            assertEquals(listOf(SavedCity(zagreb, weather)), awaitItem())
        }
    }

    @Test
    fun `adds how long ago stale weather was updated`() = runTest {
        val weather = currentWeather()
        every { cityRepository.observeCities() } returns flowOf(listOf(zagreb, split))
        every { forecastRepository.observeCurrentWeatherByCity() } returns flowOf(
            mapOf(zagreb.id to weather, split.id to weather),
        )
        every { observeStaleForecasts() } returns flowOf(mapOf(split.id to Duration.ofHours(5)))

        observeSavedCities().test {
            assertEquals(
                listOf(SavedCity(zagreb, weather), SavedCity(split, weather, updatedAgo = Duration.ofHours(5))),
                awaitItem(),
            )
            awaitComplete()
        }
    }
}
