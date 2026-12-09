package com.dmilicic.weather.di

import android.content.Context
import androidx.room.Room
import com.dmilicic.weather.data.local.WeatherDatabase
import com.dmilicic.weather.data.local.dao.AnalyticsDao
import com.dmilicic.weather.data.local.dao.CityDao
import com.dmilicic.weather.data.local.dao.ForecastDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WeatherDatabase =
        Room.databaseBuilder(context, WeatherDatabase::class.java, "weather.db").build()

    @Provides
    fun provideCityDao(database: WeatherDatabase): CityDao = database.cityDao()

    @Provides
    fun provideForecastDao(database: WeatherDatabase): ForecastDao = database.forecastDao()

    @Provides
    fun provideAnalyticsDao(database: WeatherDatabase): AnalyticsDao = database.analyticsDao()
}
