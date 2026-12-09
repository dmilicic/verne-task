package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import javax.inject.Inject

class TrackEventUseCase @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
) {

    operator fun invoke(event: AnalyticsEvent) = analyticsRepository.track(event)
}
