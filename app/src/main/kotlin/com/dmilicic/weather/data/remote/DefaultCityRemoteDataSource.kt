package com.dmilicic.weather.data.remote

import com.dmilicic.weather.data.remote.api.GeocodingApi
import com.dmilicic.weather.data.remote.mapper.toCity
import com.dmilicic.weather.domain.model.City
import java.util.Locale
import javax.inject.Inject

class DefaultCityRemoteDataSource @Inject constructor(
    private val geocodingApi: GeocodingApi,
) : CityRemoteDataSource {

    override suspend fun searchCities(query: String): List<City> =
        geocodingApi.search(
            name = query,
            count = RESULT_COUNT,
            language = Locale.getDefault().language,
        ).results.map { it.toCity() }

    private companion object {
        const val RESULT_COUNT = 15
    }
}
