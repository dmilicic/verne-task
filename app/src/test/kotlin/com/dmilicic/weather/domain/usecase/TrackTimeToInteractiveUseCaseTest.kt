package com.dmilicic.weather.domain.usecase

import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class TrackTimeToInteractiveUseCaseTest {

    private val analyticsRepository: AnalyticsRepository = mockk(relaxUnitFun = true)
    private val timeSource = TestTimeSource()
    private val trackTimeToInteractive = TrackTimeToInteractiveUseCase(analyticsRepository, timeSource)

    @Test
    fun `tracks how long the screen took to become interactive`() = runTest {
        val isInteractive = MutableStateFlow(false)
        // Undispatched, so the screen counts as opened before the clock moves
        val tracking = launch(start = CoroutineStart.UNDISPATCHED) {
            trackTimeToInteractive(AnalyticsScreen.FORECAST, isInteractive)
        }

        timeSource += 850.milliseconds
        isInteractive.value = true
        tracking.join()

        verify {
            analyticsRepository.track(AnalyticsEvent.TimeToInteractive(AnalyticsScreen.FORECAST, 850.milliseconds))
        }
    }

    @Test
    fun `tracks right away when the content is already there`() = runTest {
        trackTimeToInteractive(AnalyticsScreen.CITIES, flowOf(true))

        verify { analyticsRepository.track(AnalyticsEvent.TimeToInteractive(AnalyticsScreen.CITIES, Duration.ZERO)) }
    }

    @Test
    fun `tracks nothing when the screen never becomes interactive`() = runTest {
        trackTimeToInteractive(AnalyticsScreen.FORECAST, flowOf(false, false))

        verify(exactly = 0) { analyticsRepository.track(any()) }
    }
}
