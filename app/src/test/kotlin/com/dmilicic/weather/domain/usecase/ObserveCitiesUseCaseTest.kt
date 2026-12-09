package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveCitiesUseCaseTest {

    private val cityRepository: CityRepository = mockk()
    private val observeCities = ObserveCitiesUseCase(cityRepository)

    @Test
    fun `emits the saved cities`() = runTest {
        every { cityRepository.observeCities() } returns flowOf(listOf(zagreb, split))

        observeCities().test {
            assertEquals(listOf(zagreb, split), awaitItem())
            awaitComplete()
        }
    }
}
