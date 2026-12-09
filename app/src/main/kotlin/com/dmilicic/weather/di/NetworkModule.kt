package com.dmilicic.weather.di

import com.dmilicic.weather.BuildConfig
import com.dmilicic.weather.data.remote.ApiTimingInterceptor
import com.dmilicic.weather.data.remote.api.ForecastApi
import com.dmilicic.weather.data.remote.api.GeocodingApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(apiTimingInterceptor: ApiTimingInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(apiTimingInterceptor)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
        }
        .build()

    @Provides
    @Singleton
    fun provideGeocodingApi(client: OkHttpClient, json: Json): GeocodingApi =
        retrofit(GeocodingApi.BASE_URL, client, json).create()

    @Provides
    @Singleton
    fun provideForecastApi(client: OkHttpClient, json: Json): ForecastApi =
        retrofit(ForecastApi.BASE_URL, client, json).create()

    private fun retrofit(baseUrl: String, client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
