package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.testing.zagreb
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DeleteCityUseCaseTest {

    private val cityRepository: CityRepository = mockk(relaxUnitFun = true)
    private val deleteCity = DeleteCityUseCase(cityRepository)

    @Test
    fun `deletes the saved city`() = runTest {
        deleteCity(zagreb.id)

        coVerify { cityRepository.deleteCity(zagreb.id) }
    }
}
