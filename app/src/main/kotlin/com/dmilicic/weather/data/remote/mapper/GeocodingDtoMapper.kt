package com.dmilicic.weather.data.remote.mapper

import com.dmilicic.weather.data.remote.dto.GeocodingResultDto
import com.dmilicic.weather.domain.model.City

fun GeocodingResultDto.toCity() = City(
    id = id,
    name = name,
    region = region,
    country = country,
    latitude = latitude,
    longitude = longitude,
)
