package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SearchCitiesUseCaseTest {

    private val cityRepository: CityRepository = mockk()
    private val searchCities = SearchCitiesUseCase(cityRepository)

    @Test
    fun `returns cities found by the repository`() = runTest {
        coEvery { cityRepository.searchCities("Zag") } returns listOf(zagreb)

        val result = searchCities("Zag")

        assertEquals(listOf(zagreb), result.getOrThrow())
    }

    @Test
    fun `trims the query before searching`() = runTest {
        coEvery { cityRepository.searchCities("Split") } returns listOf(split)

        val result = searchCities("  Split ")

        assertEquals(listOf(split), result.getOrThrow())
    }

    @Test
    fun `skips the request when the query is too short`() = runTest {
        val results = listOf("", "   ", "Z", " Z ").map { searchCities(it) }

        results.forEach { assertEquals(emptyList<Any>(), it.getOrThrow()) }
        coVerify(exactly = 0) { cityRepository.searchCities(any()) }
    }

    @Test
    fun `returns failure when the request fails`() = runTest {
        coEvery { cityRepository.searchCities(any()) } throws IOException("offline")

        val result = searchCities("Zagreb")

        assertTrue(result.exceptionOrNull() is IOException)
    }
}
