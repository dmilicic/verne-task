package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import kotlin.time.TimeSource

class TrackTimeToInteractiveUseCase @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val timeSource: TimeSource,
) {

    /** Measures from this call until [isInteractive] first emits true, so call it as the screen opens. */
    suspend operator fun invoke(screen: AnalyticsScreen, isInteractive: Flow<Boolean>) {
        val openedAt = timeSource.markNow()
        isInteractive.firstOrNull { it } ?: return
        analyticsRepository.track(AnalyticsEvent.TimeToInteractive(screen, openedAt.elapsedNow()))
    }
}
