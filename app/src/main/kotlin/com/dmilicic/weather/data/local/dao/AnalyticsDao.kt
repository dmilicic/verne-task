package com.dmilicic.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import com.dmilicic.weather.data.local.entity.AnalyticsEventEntity

@Dao
interface AnalyticsDao {

    @Insert
    suspend fun insert(event: AnalyticsEventEntity)
}
