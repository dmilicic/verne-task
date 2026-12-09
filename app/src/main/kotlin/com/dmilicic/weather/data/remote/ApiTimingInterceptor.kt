package com.dmilicic.weather.data.remote

import com.dmilicic.weather.data.remote.api.ForecastApi
import com.dmilicic.weather.data.remote.api.GeocodingApi
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.ApiEndpoint
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import javax.inject.Inject
import kotlin.time.TimeSource

class ApiTimingInterceptor @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val timeSource: TimeSource,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val endpoint = request.endpoint() ?: return chain.proceed(request)

        val start = timeSource.markNow()
        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            analyticsRepository.track(AnalyticsEvent.ApiResponse(endpoint, statusCode = null, start.elapsedNow()))
            throw e
        }
        // Measured until the headers arrive, the body is streamed afterwards while it's being parsed
        analyticsRepository.track(AnalyticsEvent.ApiResponse(endpoint, response.code, start.elapsedNow()))
        return response
    }

    // Retrofit tags every request with the interface method that made it
    private fun Request.endpoint(): ApiEndpoint? = when (tag(Invocation::class.java)?.service()) {
        GeocodingApi::class.java -> ApiEndpoint.CITY_SEARCH
        ForecastApi::class.java -> ApiEndpoint.FORECAST
        else -> null
    }
}
