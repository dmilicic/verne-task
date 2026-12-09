package com.dmilicic.weather.ui.cities

import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.CityClickSource
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.usecase.DeleteCityUseCase
import com.dmilicic.weather.domain.usecase.ObserveCitiesUseCase
import com.dmilicic.weather.domain.usecase.ObserveCurrentWeatherUseCase
import com.dmilicic.weather.domain.usecase.ObserveStaleForecastsUseCase
import com.dmilicic.weather.domain.usecase.RefreshAllForecastsUseCase
import com.dmilicic.weather.domain.usecase.SaveCityUseCase
import com.dmilicic.weather.domain.usecase.SearchCitiesUseCase
import com.dmilicic.weather.domain.usecase.TrackEventUseCase
import com.dmilicic.weather.domain.usecase.TrackTimeToInteractiveUseCase
import com.dmilicic.weather.testing.MainDispatcherRule
import com.dmilicic.weather.testing.collectInBackground
import com.dmilicic.weather.testing.currentWeather
import com.dmilicic.weather.testing.split
import com.dmilicic.weather.testing.zagreb
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class CitiesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cities = MutableStateFlow(listOf(zagreb, split))
    private val weatherByCity = MutableStateFlow<Map<Long, CurrentWeather>>(emptyMap())
    private val staleForecasts = MutableStateFlow<Map<Long, Duration>>(emptyMap())

    private val observeCities: ObserveCitiesUseCase = mockk()
    private val observeCurrentWeather: ObserveCurrentWeatherUseCase = mockk()
    private val observeStaleForecasts: ObserveStaleForecastsUseCase = mockk()
    private val searchCities: SearchCitiesUseCase = mockk()
    private val saveCity: SaveCityUseCase = mockk(relaxUnitFun = true)
    private val deleteCity: DeleteCityUseCase = mockk(relaxUnitFun = true)
    private val refreshAllForecasts: RefreshAllForecastsUseCase = mockk()
    private val trackEvent: TrackEventUseCase = mockk(relaxUnitFun = true)
    private val trackTimeToInteractive: TrackTimeToInteractiveUseCase = mockk(relaxUnitFun = true)

    private lateinit var viewModel: CitiesViewModel

    @Before
    fun setUp() {
        every { observeCities() } returns cities
        every { observeCurrentWeather() } returns weatherByCity
        every { observeStaleForecasts() } returns staleForecasts
        coEvery { refreshAllForecasts() } returns Result.success(Unit)

        viewModel = CitiesViewModel(
            observeCities = observeCities,
            observeCurrentWeather = observeCurrentWeather,
            observeStaleForecasts = observeStaleForecasts,
            searchCities = searchCities,
            saveCity = saveCity,
            deleteCity = deleteCity,
            refreshAllForecasts = refreshAllForecasts,
            trackEvent = trackEvent,
            trackTimeToInteractive = trackTimeToInteractive,
        )
    }

    @Test
    fun `pairs every saved city with its current weather in the order they were added`() = runTest {
        weatherByCity.value = mapOf(split.id to currentWeather(temperature = 12.0))
        collectInBackground(viewModel.uiState)

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(listOf(zagreb, split), state.cities.keys.toList())
        assertNull(state.cities[zagreb])
        assertEquals(currentWeather(temperature = 12.0), state.cities[split])
    }

    @Test
    fun `shows how long ago the weather was downloaded only for stale cities`() = runTest {
        staleForecasts.value = mapOf(split.id to Duration.ofHours(2))
        collectInBackground(viewModel.uiState)

        assertEquals(mapOf(split to Duration.ofHours(2)), viewModel.uiState.value.updatedAgo)
    }

    @Test
    fun `shows the refresh indicator until the refresh is done`() = runTest {
        val refresh = CompletableDeferred<Result<Unit>>()
        coEvery { refreshAllForecasts() } coAnswers { refresh.await() }
        collectInBackground(viewModel.uiState)

        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isRefreshing)

        refresh.complete(Result.success(Unit))
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `shows a message when the refresh fails until it is shown`() = runTest {
        coEvery { refreshAllForecasts() } returns Result.failure(IOException("offline"))
        collectInBackground(viewModel.uiState)

        viewModel.refresh()
        assertEquals(R.string.error_network, viewModel.uiState.value.message)

        viewModel.onMessageShown()
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `ignores a refresh while another one is running`() = runTest {
        coEvery { refreshAllForecasts() } coAnswers { CompletableDeferred<Result<Unit>>().await() }

        viewModel.refresh()
        viewModel.refresh()

        coVerify(exactly = 1) { refreshAllForecasts() }
    }

    @Test
    fun `searches once the user stops typing`() = runTest {
        coEvery { searchCities(any()) } returns Result.success(listOf(zagreb))
        collectInBackground(viewModel.searchState)

        viewModel.onQueryChange("Za")
        advanceTimeBy(100)
        viewModel.onQueryChange("Zag")
        advanceUntilIdle()

        assertEquals(SearchState.Results(listOf(zagreb)), viewModel.searchState.value)
        coVerify(exactly = 0) { searchCities("Za") }
        coVerify(exactly = 1) { searchCities("Zag") }
    }

    @Test
    fun `shows an error when the search fails`() = runTest {
        coEvery { searchCities(any()) } returns Result.failure(IOException("offline"))
        collectInBackground(viewModel.searchState)

        viewModel.onQueryChange("Zagreb")
        advanceUntilIdle()

        assertEquals(SearchState.Error(R.string.error_network), viewModel.searchState.value)
    }

    @Test
    fun `clearing the query hides the search results`() = runTest {
        coEvery { searchCities(any()) } returns Result.success(listOf(zagreb))
        collectInBackground(viewModel.searchState)
        viewModel.onQueryChange("Zagreb")
        advanceUntilIdle()

        viewModel.onQueryChange("")
        advanceUntilIdle()

        assertEquals(SearchState.Idle, viewModel.searchState.value)
    }

    @Test
    fun `opens the forecast of a search result only once the city is saved`() = runTest {
        val save = CompletableDeferred<Unit>()
        coEvery { saveCity(zagreb) } coAnswers { save.await() }
        var opened = false

        viewModel.onSearchResultClick(zagreb, onSaved = { opened = true })
        assertFalse(opened)

        save.complete(Unit)
        assertTrue(opened)
    }

    @Test
    fun `tracks whether a city was picked from the saved cities or the search results`() = runTest {
        viewModel.onSavedCityClick(zagreb)
        viewModel.onSearchResultClick(split, onSaved = {})

        verify { trackEvent(AnalyticsEvent.CityClick(zagreb.id, zagreb.name, CityClickSource.SAVED_CITIES)) }
        verify { trackEvent(AnalyticsEvent.CityClick(split.id, split.name, CityClickSource.SEARCH_RESULTS)) }
    }
}
