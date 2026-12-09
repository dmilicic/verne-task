package com.dmilicic.weather.domain.usecase

import app.cash.turbine.test
import com.dmilicic.weather.domain.repository.ForecastRepository
import com.dmilicic.weather.testing.dailyForecast
import com.dmilicic.weather.testing.forecast
import com.dmilicic.weather.testing.hourlyForecast
import com.dmilicic.weather.testing.zagreb
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class ObserveForecastUseCaseTest {

    private val forecastRepository: ForecastRepository = mockk()

    // 10:30 UTC is 11:30 in Zagreb and 19:30 in Tokyo
    private val clock = Clock.fixed(Instant.parse("2026-12-07T10:30:00Z"), ZoneOffset.UTC)
    private val observeForecast = ObserveForecastUseCase(forecastRepository, clock)

    private val today = LocalDate.of(2026, 12, 7)
    private val midnight = today.atStartOfDay()
    private val twoDaysOfHours = List(48) { hourlyForecast(midnight.plusHours(it.toLong())) }

    @Test
    fun `leaves a forecast with nothing in the past as it is`() = runTest {
        val cached = forecast(
            hourly = List(24) { hourlyForecast(midnight.plusHours(11L + it)) },
            daily = List(7) { dailyForecast(today.plusDays(it.toLong())) },
        )
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(cached)

        observeForecast(zagreb.id).test {
            assertEquals(cached, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `starts the hourly forecast at the current hour in the city's time zone`() = runTest {
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(forecast(hourly = twoDaysOfHours))

        observeForecast(zagreb.id).test {
            assertEquals(LocalDateTime.of(2026, 12, 7, 11, 0), awaitItem()?.hourly?.first()?.time)
            awaitComplete()
        }
    }

    @Test
    fun `uses the forecast's time zone rather than the device's`() = runTest {
        val tokyoForecast = forecast(timeZone = ZoneId.of("Asia/Tokyo"), hourly = twoDaysOfHours)
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(tokyoForecast)

        observeForecast(zagreb.id).test {
            assertEquals(LocalDateTime.of(2026, 12, 7, 19, 0), awaitItem()?.hourly?.first()?.time)
            awaitComplete()
        }
    }

    @Test
    fun `limits the hourly forecast to 24 hours`() = runTest {
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(forecast(hourly = twoDaysOfHours))

        observeForecast(zagreb.id).test {
            val hours = awaitItem()!!.hourly
            assertEquals(24, hours.size)
            assertEquals(LocalDateTime.of(2026, 12, 8, 10, 0), hours.last().time)
            awaitComplete()
        }
    }

    @Test
    fun `keeps what's left when the cache doesn't cover the next 24 hours`() = runTest {
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(forecast(hourly = twoDaysOfHours.take(24)))

        observeForecast(zagreb.id).test {
            assertEquals(13, awaitItem()?.hourly?.size)
            awaitComplete()
        }
    }

    @Test
    fun `drops days that already passed when the cache is old`() = runTest {
        val cachedTwoDaysAgo = List(7) { dailyForecast(today.minusDays(2).plusDays(it.toLong())) }
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(forecast(daily = cachedTwoDaysAgo))

        observeForecast(zagreb.id).test {
            val days = awaitItem()!!.daily
            assertEquals(today, days.first().date)
            assertEquals(5, days.size)
            awaitComplete()
        }
    }

    @Test
    fun `decides what today is in the city's time zone`() = runTest {
        // Noon UTC is already 1 AM on December 8th in Auckland
        val noonUtc = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)
        val observeForecast = ObserveForecastUseCase(forecastRepository, noonUtc)
        val aucklandForecast = forecast(
            timeZone = ZoneId.of("Pacific/Auckland"),
            daily = List(3) { dailyForecast(today.plusDays(it.toLong())) },
        )
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(aucklandForecast)

        observeForecast(zagreb.id).test {
            assertEquals(today.plusDays(1), awaitItem()?.daily?.first()?.date)
            awaitComplete()
        }
    }

    @Test
    fun `emits null when nothing is cached`() = runTest {
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(null)

        observeForecast(zagreb.id).test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `doesn't emit again when the cache emits the same forecast`() = runTest {
        // Room emits again whenever any city's forecast is replaced
        val cached = forecast(hourly = twoDaysOfHours)
        every { forecastRepository.observeForecast(zagreb.id) } returns flowOf(cached, cached.copy())

        observeForecast(zagreb.id).test {
            awaitItem()
            awaitComplete()
        }
    }
}
