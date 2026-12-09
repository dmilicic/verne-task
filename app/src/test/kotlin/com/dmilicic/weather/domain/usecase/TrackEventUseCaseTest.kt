package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class TrackEventUseCaseTest {

    private val analyticsRepository: AnalyticsRepository = mockk(relaxUnitFun = true)
    private val trackEvent = TrackEventUseCase(analyticsRepository)

    @Test
    fun `hands the event over to the repository`() {
        val event = AnalyticsEvent.ScreenView(AnalyticsScreen.CITIES)

        trackEvent(event)

        verify { analyticsRepository.track(event) }
    }
}
