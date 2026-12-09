package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.testing.zagreb
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SaveCityUseCaseTest {

    private val cityRepository: CityRepository = mockk(relaxUnitFun = true)
    private val saveCity = SaveCityUseCase(cityRepository)

    @Test
    fun `saves the city`() = runTest {
        saveCity(zagreb)

        coVerify { cityRepository.saveCity(zagreb) }
    }
}
