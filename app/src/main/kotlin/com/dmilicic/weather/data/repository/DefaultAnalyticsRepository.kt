package com.dmilicic.weather.data.repository

import com.dmilicic.weather.data.local.AnalyticsLocalDataSource
import com.dmilicic.weather.di.ApplicationScope
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import com.dmilicic.weather.domain.util.runCatchingCancellable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject

/**
 * Only stores events locally. A real implementation would add a remote data source
 * that uploads them in batches and clears what was sent.
 */
class DefaultAnalyticsRepository @Inject constructor(
    private val localDataSource: AnalyticsLocalDataSource,
    private val clock: Clock,
    @ApplicationScope private val scope: CoroutineScope,
) : AnalyticsRepository {

    override fun track(event: AnalyticsEvent) {
        val timestamp = clock.instant()
        scope.launch {
            // Losing an analytics event isn't worth crashing the app over
            runCatchingCancellable { localDataSource.saveEvent(event, timestamp) }
        }
    }
}
