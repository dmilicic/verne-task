package com.dmilicic.weather.di

import com.dmilicic.weather.data.local.AnalyticsLocalDataSource
import com.dmilicic.weather.data.local.CityLocalDataSource
import com.dmilicic.weather.data.local.DefaultAnalyticsLocalDataSource
import com.dmilicic.weather.data.local.DefaultCityLocalDataSource
import com.dmilicic.weather.data.local.DefaultForecastLocalDataSource
import com.dmilicic.weather.data.local.ForecastLocalDataSource
import com.dmilicic.weather.data.remote.CityRemoteDataSource
import com.dmilicic.weather.data.remote.DefaultCityRemoteDataSource
import com.dmilicic.weather.data.remote.DefaultForecastRemoteDataSource
import com.dmilicic.weather.data.remote.ForecastRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataSourceModule {

    @Binds
    fun bindCityRemoteDataSource(dataSource: DefaultCityRemoteDataSource): CityRemoteDataSource

    @Binds
    fun bindCityLocalDataSource(dataSource: DefaultCityLocalDataSource): CityLocalDataSource

    @Binds
    fun bindForecastRemoteDataSource(dataSource: DefaultForecastRemoteDataSource): ForecastRemoteDataSource

    @Binds
    fun bindForecastLocalDataSource(dataSource: DefaultForecastLocalDataSource): ForecastLocalDataSource

    @Binds
    fun bindAnalyticsLocalDataSource(dataSource: DefaultAnalyticsLocalDataSource): AnalyticsLocalDataSource
}
