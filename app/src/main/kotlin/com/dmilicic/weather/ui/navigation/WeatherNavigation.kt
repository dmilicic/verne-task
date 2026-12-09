package com.dmilicic.weather.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dmilicic.weather.ui.cities.CitiesScreen
import com.dmilicic.weather.ui.forecast.ForecastScreen
import com.dmilicic.weather.ui.forecast.ForecastViewModel
import kotlinx.serialization.Serializable

@Serializable
data object CitiesDestination : NavKey

@Serializable
data class ForecastDestination(val cityId: Long) : NavKey

@Composable
fun WeatherNavigation() {
    val backStack = rememberNavBackStack(CitiesDestination)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Scopes each screen's ViewModel to its back stack entry
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<CitiesDestination> {
                CitiesScreen(onCityClick = { cityId -> backStack.add(ForecastDestination(cityId)) })
            }
            entry<ForecastDestination> { destination ->
                ForecastScreen(
                    viewModel = hiltViewModel<ForecastViewModel, ForecastViewModel.Factory> { factory ->
                        factory.create(destination.cityId)
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
