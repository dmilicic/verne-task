package com.dmilicic.weather.domain.repository

import com.dmilicic.weather.domain.model.AnalyticsEvent

interface AnalyticsRepository {

    /** Fire and forget, events are stored in the background so tracking never slows down the caller. */
    fun track(event: AnalyticsEvent)
}
