package com.dmilicic.weather.data.local

import com.dmilicic.weather.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityLocalDataSource {
    fun observeCities(): Flow<List<City>>
    fun observeCity(id: Long): Flow<City?>
    suspend fun getCities(): List<City>
    suspend fun getCity(id: Long): City?
    suspend fun saveCity(city: City)
    suspend fun deleteCity(id: Long)
}
