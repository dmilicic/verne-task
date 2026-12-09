package com.dmilicic.weather.data.repository

import com.dmilicic.weather.data.local.CityLocalDataSource
import com.dmilicic.weather.data.remote.CityRemoteDataSource
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DefaultCityRepository @Inject constructor(
    private val remoteDataSource: CityRemoteDataSource,
    private val localDataSource: CityLocalDataSource,
) : CityRepository {

    override suspend fun searchCities(query: String): List<City> = remoteDataSource.searchCities(query)

    override fun observeCities(): Flow<List<City>> = localDataSource.observeCities()

    override fun observeCity(id: Long): Flow<City?> = localDataSource.observeCity(id)

    override suspend fun getCities(): List<City> = localDataSource.getCities()

    override suspend fun getCity(id: Long): City? = localDataSource.getCity(id)

    override suspend fun saveCity(city: City) = localDataSource.saveCity(city)

    override suspend fun deleteCity(id: Long) = localDataSource.deleteCity(id)
}
