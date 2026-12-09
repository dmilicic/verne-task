package com.dmilicic.weather.domain.repository

import com.dmilicic.weather.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    suspend fun searchCities(query: String): List<City>
    fun observeCities(): Flow<List<City>>
    fun observeCity(id: Long): Flow<City?>
    suspend fun getCities(): List<City>
    suspend fun getCity(id: Long): City?
    suspend fun saveCity(city: City)
    suspend fun deleteCity(id: Long)
}
