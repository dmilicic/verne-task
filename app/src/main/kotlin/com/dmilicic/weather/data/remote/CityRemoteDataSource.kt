package com.dmilicic.weather.data.remote

import com.dmilicic.weather.domain.model.City

interface CityRemoteDataSource {
    suspend fun searchCities(query: String): List<City>
}
