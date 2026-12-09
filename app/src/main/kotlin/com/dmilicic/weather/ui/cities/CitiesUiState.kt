package com.dmilicic.weather.ui.cities

import androidx.annotation.StringRes
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import java.time.Duration

data class CitiesUiState(
    val isLoading: Boolean = true,
    /** Saved cities in the order they were added, with their current weather once it's downloaded. */
    val cities: Map<City, CurrentWeather?> = emptyMap(),
    /** How long ago the weather was downloaded, only for cities where it's stale. */
    val updatedAgo: Map<City, Duration> = emptyMap(),
    val isRefreshing: Boolean = false,
    @StringRes val message: Int? = null,
)

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Results(val cities: List<City>) : SearchState
    data class Error(@StringRes val message: Int) : SearchState
}
