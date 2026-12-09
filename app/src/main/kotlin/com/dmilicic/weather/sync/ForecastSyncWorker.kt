package com.dmilicic.weather.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dmilicic.weather.domain.usecase.RefreshAllForecastsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException

@HiltWorker
class ForecastSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val refreshSavedForecasts: RefreshAllForecastsUseCase,
) : CoroutineWorker(context, params) {

    // Forced because runs land right around the 15 minute mark, and a cache that is a few seconds
    // younger than that would be skipped until the next run
    override suspend fun doWork(): Result =
        refreshSavedForecasts(force = true).fold(
            onSuccess = { Result.success() },
            // A network error is worth another try, anything else would just fail again
            onFailure = { if (it is IOException) Result.retry() else Result.failure() },
        )
}
