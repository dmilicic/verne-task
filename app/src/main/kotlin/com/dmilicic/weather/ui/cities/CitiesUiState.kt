package com.dmilicic.weather.ui.cities

import androidx.annotation.StringRes
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.SavedCity

data class CitiesUiState(
    val isLoading: Boolean = true,
    val cities: List<SavedCity> = emptyList(),
    val isRefreshing: Boolean = false,
    @StringRes val message: Int? = null,
)

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Results(val cities: List<City>) : SearchState
    data class Error(@StringRes val message: Int) : SearchState
}
