package com.dmilicic.weather.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import javax.inject.Inject

class ForecastSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun schedule() {
        val request = PeriodicWorkRequestBuilder<ForecastSyncWorker>(SYNC_INTERVAL)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()

        // Looked up here instead of injected, so WorkManager is only created after Hilt set up the worker factory.
        // UPDATE keeps the current schedule, calling this on every app start doesn't push the next sync back.
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    private companion object {
        const val WORK_NAME = "forecast_sync"

        // Also the shortest interval WorkManager allows
        val SYNC_INTERVAL: Duration = Duration.ofMinutes(15)
    }
}
