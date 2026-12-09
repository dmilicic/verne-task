package com.dmilicic.weather.ui.cities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CityClickSource
import com.dmilicic.weather.domain.usecase.DeleteCityUseCase
import com.dmilicic.weather.domain.usecase.ObserveCitiesUseCase
import com.dmilicic.weather.domain.usecase.ObserveCurrentWeatherUseCase
import com.dmilicic.weather.domain.usecase.ObserveStaleForecastsUseCase
import com.dmilicic.weather.domain.usecase.RefreshAllForecastsUseCase
import com.dmilicic.weather.domain.usecase.SaveCityUseCase
import com.dmilicic.weather.domain.usecase.SearchCitiesUseCase
import com.dmilicic.weather.domain.usecase.TrackEventUseCase
import com.dmilicic.weather.domain.usecase.TrackTimeToInteractiveUseCase
import com.dmilicic.weather.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitiesViewModel @Inject constructor(
    observeCities: ObserveCitiesUseCase,
    observeCurrentWeather: ObserveCurrentWeatherUseCase,
    observeStaleForecasts: ObserveStaleForecastsUseCase,
    private val searchCities: SearchCitiesUseCase,
    private val saveCity: SaveCityUseCase,
    private val deleteCity: DeleteCityUseCase,
    private val refreshSavedForecasts: RefreshAllForecastsUseCase,
    private val trackEvent: TrackEventUseCase,
    trackTimeToInteractive: TrackTimeToInteractiveUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val message = MutableStateFlow<Int?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private var refreshJob: Job? = null

    val uiState: StateFlow<CitiesUiState> =
        combine(
            observeCities(),
            observeCurrentWeather(),
            observeStaleForecasts(),
            isRefreshing,
            message,
        ) { cities, weatherByCity, staleForecasts, isRefreshing, message ->
            CitiesUiState(
                isLoading = false,
                // associateWith keeps the cities in the order they came in
                cities = cities.associateWith { weatherByCity[it.id] },
                updatedAgo = cities.mapNotNull { city -> staleForecasts[city.id]?.let { city to it } }.toMap(),
                isRefreshing = isRefreshing,
                message = message,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CitiesUiState())

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchState: StateFlow<SearchState> = query
        .debounce { if (it.isBlank()) 0 else SEARCH_DEBOUNCE_MS }
        .distinctUntilChanged()
        .transformLatest { query ->
            if (query.isBlank()) {
                emit(SearchState.Idle)
                return@transformLatest
            }
            emit(SearchState.Loading)
            searchCities(query).fold(
                onSuccess = { emit(SearchState.Results(it)) },
                onFailure = { emit(SearchState.Error(it.toErrorMessage())) },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchState.Idle)

    init {
        viewModelScope.launch {
            trackTimeToInteractive(AnalyticsScreen.CITIES, uiState.map { !it.isLoading })
        }
    }

    fun onScreenShown() {
        trackEvent(AnalyticsEvent.ScreenView(AnalyticsScreen.CITIES))
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onSavedCityClick(city: City) {
        trackEvent(AnalyticsEvent.CityClick(city.id, city.name, CityClickSource.SAVED_CITIES))
    }

    fun onSearchResultClick(city: City, onSaved: () -> Unit) {
        trackEvent(AnalyticsEvent.CityClick(city.id, city.name, CityClickSource.SEARCH_RESULTS))
        viewModelScope.launch {
            saveCity(city)
            onSaved()
        }
    }

    fun onDeleteCity(cityId: Long) {
        viewModelScope.launch { deleteCity(cityId) }
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            isRefreshing.value = true
            refreshSavedForecasts().onFailure { message.value = it.toErrorMessage() }
            isRefreshing.value = false
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
