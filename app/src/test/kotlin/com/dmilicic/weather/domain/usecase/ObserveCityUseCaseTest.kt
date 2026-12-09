package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveCityUseCaseTest {

    private val cityRepository: CityRepository = mockk()
    private val observeCity = ObserveCityUseCase(cityRepository)

    @Test
    fun `emits the saved city`() = runTest {
        every { cityRepository.observeCity(zagreb.id) } returns flowOf(zagreb)

        observeCity(zagreb.id).test {
            assertEquals(zagreb, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `emits null for a city that isn't saved`() = runTest {
        every { cityRepository.observeCity(42) } returns flowOf(null)

        observeCity(42).test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }
}
