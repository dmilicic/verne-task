package com.dmilicic.weather.di

import com.dmilicic.weather.data.repository.DefaultAnalyticsRepository
import com.dmilicic.weather.data.repository.DefaultCityRepository
import com.dmilicic.weather.data.repository.DefaultForecastRepository
import com.dmilicic.weather.domain.repository.AnalyticsRepository
import com.dmilicic.weather.domain.repository.CityRepository
import com.dmilicic.weather.domain.repository.ForecastRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindCityRepository(repository: DefaultCityRepository): CityRepository

    @Binds
    fun bindForecastRepository(repository: DefaultForecastRepository): ForecastRepository

    @Binds
    fun bindAnalyticsRepository(repository: DefaultAnalyticsRepository): AnalyticsRepository
}
