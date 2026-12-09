package com.dmilicic.weather.data.local.mapper

import com.dmilicic.weather.data.local.entity.CityEntity
import com.dmilicic.weather.domain.model.City
import java.time.Instant

fun CityEntity.toCity() = City(
    id = id,
    name = name,
    region = region,
    country = country,
    latitude = latitude,
    longitude = longitude,
)

fun City.toEntity(addedAt: Instant) = CityEntity(
    id = id,
    name = name,
    region = region,
    country = country,
    latitude = latitude,
    longitude = longitude,
    addedAt = addedAt,
)
