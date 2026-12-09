package com.dmilicic.weather.data.repository

import com.dmilicic.weather.data.local.AnalyticsLocalDataSource
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.AnalyticsScreen
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAnalyticsRepositoryTest {

    private val now = Instant.parse("2026-12-08T10:00:00Z")
    private val event = AnalyticsEvent.ScreenView(AnalyticsScreen.CITIES)
    private val localDataSource: AnalyticsLocalDataSource = mockk(relaxUnitFun = true)

    private fun TestScope.repository() =
        DefaultAnalyticsRepository(localDataSource, Clock.fixed(now, ZoneOffset.UTC), scope = this)

    @Test
    fun `stores the event in the background with the time it was tracked`() = runTest {
        val repository = repository()

        repository.track(event)
        coVerify(exactly = 0) { localDataSource.saveEvent(any(), any()) }

        advanceUntilIdle()
        coVerify { localDataSource.saveEvent(event, now) }
    }

    @Test
    fun `a failed write is dropped instead of crashing`() = runTest {
        coEvery { localDataSource.saveEvent(any(), any()) } throws IllegalStateException("disk full")

        repository().track(event)
        advanceUntilIdle()

        // The test scope fails the test if the exception escaped the launched write
        coVerify { localDataSource.saveEvent(event, now) }
    }
}
