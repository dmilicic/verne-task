package com.dmilicic.weather.data.local

import com.dmilicic.weather.data.local.dao.CityDao
import com.dmilicic.weather.data.local.mapper.toCity
import com.dmilicic.weather.data.local.mapper.toEntity
import com.dmilicic.weather.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject

class DefaultCityLocalDataSource @Inject constructor(
    private val cityDao: CityDao,
    private val clock: Clock,
) : CityLocalDataSource {

    override fun observeCities(): Flow<List<City>> =
        cityDao.observeCities().map { cities -> cities.map { it.toCity() } }

    override fun observeCity(id: Long): Flow<City?> =
        cityDao.observeCity(id).map { it?.toCity() }

    override suspend fun getCities(): List<City> =
        cityDao.getCities().map { it.toCity() }

    override suspend fun getCity(id: Long): City? =
        cityDao.getCity(id)?.toCity()

    override suspend fun saveCity(city: City) {
        cityDao.insert(city.toEntity(addedAt = clock.instant()))
    }

    override suspend fun deleteCity(id: Long) {
        cityDao.delete(id)
    }
}
