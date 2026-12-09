package com.dmilicic.weather.ui.forecast

import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.Forecast
import com.dmilicic.weather.domain.usecase.ObserveCityUseCase
import com.dmilicic.weather.domain.usecase.ObserveForecastUseCase
import com.dmilicic.weather.domain.usecase.ObserveStaleForecastsUseCase
import com.dmilicic.weather.domain.usecase.RefreshForecastUseCase
import com.dmilicic.weather.domain.usecase.TrackEventUseCase
import com.dmilicic.weather.domain.usecase.TrackTimeToInteractiveUseCase
import com.dmilicic.weather.testing.MainDispatcherRule
import com.dmilicic.weather.testing.collectInBackground
import com.dmilicic.weather.testing.dailyForecast
import com.dmilicic.weather.testing.forecast
import com.dmilicic.weather.testing.hourlyForecast
import com.dmilicic.weather.testing.zagreb
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
import java.time.LocalDate
import java.time.LocalDateTime

class ForecastViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cachedForecast = MutableStateFlow<Forecast?>(
        forecast(
            hourly = listOf(hourlyForecast(LocalDateTime.of(2026, 12, 7, 12, 0))),
            daily = listOf(dailyForecast(LocalDate.of(2026, 12, 7))),
        ),
    )
    private val updatedAgo = MutableStateFlow<Duration?>(null)

    private val observeCity: ObserveCityUseCase = mockk()
    private val observeForecast: ObserveForecastUseCase = mockk()
    private val observeStaleForecasts: ObserveStaleForecastsUseCase = mockk()
    private val refreshForecast: RefreshForecastUseCase = mockk()
    private val trackEvent: TrackEventUseCase = mockk(relaxUnitFun = true)
    private val trackTimeToInteractive: TrackTimeToInteractiveUseCase = mockk(relaxUnitFun = true)

    private lateinit var viewModel: ForecastViewModel

    @Before
    fun setUp() {
        every { observeCity(zagreb.id) } returns flowOf(zagreb)
        every { observeForecast(zagreb.id) } returns cachedForecast
        every { observeStaleForecasts(zagreb.id) } returns updatedAgo
        coEvery { refreshForecast(any(), any()) } returns Result.success(Unit)

        viewModel = ForecastViewModel(
            cityId = zagreb.id,
            observeCity = observeCity,
            observeForecast = observeForecast,
            observeStaleForecasts = observeStaleForecasts,
            refreshForecast = refreshForecast,
            trackEvent = trackEvent,
            trackTimeToInteractive = trackTimeToInteractive,
        )
    }

    @Test
    fun `shows the city with its cached forecast`() = runTest {
        collectInBackground(viewModel.uiState)
        val forecast = checkNotNull(cachedForecast.value)

        val expected = ForecastUiState(
            city = zagreb,
            current = forecast.current,
            hourly = forecast.hourly,
            daily = forecast.daily,
        )
        assertEquals(expected, viewModel.uiState.value)
    }

    @Test
    fun `refreshing as the screen opens does not force a download or show the indicator`() = runTest {
        coEvery { refreshForecast(any(), any()) } coAnswers { CompletableDeferred<Result<Unit>>().await() }
        collectInBackground(viewModel.uiState)

        viewModel.refreshIfStale()

        assertFalse(viewModel.uiState.value.isRefreshing)
        coVerify { refreshForecast(zagreb.id, force = false) }
    }

    @Test
    fun `pull to refresh forces a download and shows the indicator until it is done`() = runTest {
        val refresh = CompletableDeferred<Result<Unit>>()
        coEvery { refreshForecast(any(), any()) } coAnswers { refresh.await() }
        collectInBackground(viewModel.uiState)

        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isRefreshing)
        coVerify { refreshForecast(zagreb.id, force = true) }

        refresh.complete(Result.success(Unit))
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `hides the stale warning while a refresh could still replace the forecast`() = runTest {
        val refresh = CompletableDeferred<Result<Unit>>()
        coEvery { refreshForecast(any(), any()) } coAnswers { refresh.await() }
        updatedAgo.value = Duration.ofHours(2)
        collectInBackground(viewModel.uiState)

        viewModel.refreshIfStale()
        assertNull(viewModel.uiState.value.updatedAgo)

        refresh.complete(Result.failure(IOException("offline")))
        assertEquals(Duration.ofHours(2), viewModel.uiState.value.updatedAgo)
    }

    @Test
    fun `shows an error when the refresh fails until it is shown`() = runTest {
        coEvery { refreshForecast(any(), any()) } returns Result.failure(IOException("offline"))
        collectInBackground(viewModel.uiState)

        viewModel.refresh()
        assertEquals(R.string.error_network, viewModel.uiState.value.errorMessage)

        viewModel.onErrorShown()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `ignores a refresh while another one is running`() = runTest {
        coEvery { refreshForecast(any(), any()) } coAnswers { CompletableDeferred<Result<Unit>>().await() }

        viewModel.refreshIfStale()
        viewModel.refresh()

        coVerify(exactly = 1) { refreshForecast(any(), any()) }
    }
}
