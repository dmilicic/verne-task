package com.dmilicic.weather.data.remote

import com.dmilicic.weather.data.remote.api.ForecastApi
import com.dmilicic.weather.data.remote.api.GeocodingApi
import com.dmilicic.weather.domain.model.AnalyticsEvent
import com.dmilicic.weather.domain.model.ApiEndpoint
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Invocation
import java.net.SocketTimeoutException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class ApiTimingInterceptorTest {

    private val analyticsRepository: AnalyticsRepository = mockk(relaxUnitFun = true)
    private val timeSource = TestTimeSource()
    private val interceptor = ApiTimingInterceptor(analyticsRepository, timeSource)
    private val chain: Interceptor.Chain = mockk()

    @Test
    fun `tracks the status code and how long the call took`() {
        val request = apiRequest<GeocodingApi>()
        every { chain.request() } returns request
        every { chain.proceed(request) } answers {
            timeSource += 230.milliseconds
            response(request, code = 200)
        }

        interceptor.intercept(chain)

        verify { analyticsRepository.track(AnalyticsEvent.ApiResponse(ApiEndpoint.CITY_SEARCH, 200, 230.milliseconds)) }
    }

    @Test
    fun `tracks a failed call without a status code and rethrows the error`() {
        val request = apiRequest<ForecastApi>()
        every { chain.request() } returns request
        every { chain.proceed(request) } answers {
            timeSource += 10.seconds
            throw SocketTimeoutException()
        }

        assertThrows(SocketTimeoutException::class.java) { interceptor.intercept(chain) }

        verify { analyticsRepository.track(AnalyticsEvent.ApiResponse(ApiEndpoint.FORECAST, null, 10.seconds)) }
    }

    @Test
    fun `ignores requests that didn't come from our APIs`() {
        val request = Request.Builder().url("https://example.com/").build()
        every { chain.request() } returns request
        every { chain.proceed(request) } returns response(request, code = 200)

        interceptor.intercept(chain)

        verify(exactly = 0) { analyticsRepository.track(any()) }
    }

    private inline fun <reified T : Any> apiRequest(): Request {
        val invocation = Invocation.of(T::class.java, mockk<T>(), T::class.java.declaredMethods.first(), emptyList<Any>())
        return Request.Builder()
            .url("https://api.open-meteo.com/v1/test")
            .tag(Invocation::class.java, invocation)
            .build()
    }

    private fun response(request: Request, code: Int) = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("OK")
        .build()
}
