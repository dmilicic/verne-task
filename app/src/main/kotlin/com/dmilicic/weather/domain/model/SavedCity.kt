package com.dmilicic.weather.domain.model

import java.time.Duration

data class SavedCity(
    val city: City,
    val currentWeather: CurrentWeather?,
    /** How long ago the weather was downloaded, only set once it's old enough to warn about. */
    val updatedAgo: Duration? = null,
)
