package com.dmilicic.weather.ui.forecast

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.usecase.ObserveCityUseCase
import com.dmilicic.weather.domain.usecase.ObserveForecastUseCase
import com.dmilicic.weather.domain.usecase.ObserveStaleForecastsUseCase
import com.dmilicic.weather.domain.usecase.RefreshForecastUseCase
import com.dmilicic.weather.domain.usecase.TrackEventUseCase
import com.dmilicic.weather.domain.usecase.TrackTimeToInteractiveUseCase
import com.dmilicic.weather.ui.common.toErrorMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ForecastViewModel.Factory::class)
class ForecastViewModel @AssistedInject constructor(
    @Assisted private val cityId: Long,
    observeCity: ObserveCityUseCase,
    observeForecast: ObserveForecastUseCase,
    observeStaleForecasts: ObserveStaleForecastsUseCase,
    private val refreshForecast: RefreshForecastUseCase,
    private val trackEvent: TrackEventUseCase,
    trackTimeToInteractive: TrackTimeToInteractiveUseCase,
) : ViewModel() {

    private val refreshState = MutableStateFlow(RefreshState())
    private var refreshJob: Job? = null

    val uiState: StateFlow<ForecastUiState> = combine(
        observeCity(cityId),
        observeForecast(cityId),
        observeStaleForecasts(cityId),
        refreshState,
    ) { city, forecast, updatedAgo, refresh ->
        ForecastUiState(
            city = city,
            current = forecast?.current,
            hourly = forecast?.hourly.orEmpty(),
            daily = forecast?.daily.orEmpty(),
            // Not worth a warning while a refresh that could replace the forecast is still running
            updatedAgo = updatedAgo.takeUnless { refresh.inProgress },
            isRefreshing = refresh.showIndicator,
            errorMessage = refresh.errorMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ForecastUiState())

    init {
        viewModelScope.launch {
            trackTimeToInteractive(AnalyticsScreen.FORECAST, uiState.map { it.current != null })
        }
    }

    fun onScreenShown() {
        trackEvent(AnalyticsEvent.ScreenView(AnalyticsScreen.FORECAST))
    }

    fun refreshIfStale() = launchRefresh(force = false)

    fun refresh() = launchRefresh(force = true)

    fun onErrorShown() {
        refreshState.update { it.copy(errorMessage = null) }
    }

    private fun launchRefresh(force: Boolean) {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            // Only user initiated refreshes show the indicator, the cached forecast is already on screen otherwise
            refreshState.value = RefreshState(inProgress = true, showIndicator = force)
            val error = refreshForecast(cityId, force).exceptionOrNull()
            refreshState.value = RefreshState(errorMessage = error?.toErrorMessage())
        }
    }

    private data class RefreshState(
        val inProgress: Boolean = false,
        val showIndicator: Boolean = false,
        @StringRes val errorMessage: Int? = null,
    )

    @AssistedFactory
    interface Factory {
        fun create(cityId: Long): ForecastViewModel
    }
}
