package com.dmilicic.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dmilicic.weather.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Query("SELECT * FROM cities ORDER BY addedAt")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id")
    fun observeCity(id: Long): Flow<CityEntity?>

    @Query("SELECT * FROM cities ORDER BY addedAt")
    suspend fun getCities(): List<CityEntity>

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getCity(id: Long): CityEntity?

    // Ignore so picking an already saved city keeps its place in the list
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(city: CityEntity)

    @Query("DELETE FROM cities WHERE id = :id")
    suspend fun delete(id: Long)
}
