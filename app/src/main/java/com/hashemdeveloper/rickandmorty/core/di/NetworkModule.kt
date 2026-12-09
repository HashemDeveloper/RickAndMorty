package com.hashemdeveloper.rickandmorty.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.hashemdeveloper.rickandmorty.data.remote.RickMortyApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Provides network-related dependencies such as [OkHttpClient], [Retrofit], and [RickMortyApiService]
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides an instance of [OkHttpClient].
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder().build()
    }

    /**
     * Provides an instance of [Retrofit].
     *
     * @param client The [OkHttpClient] instance used for network requests.
     * @return An instance of [Retrofit].
     */
    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Provides an instance of [RickMortyApiService].
     *
     * @param retrofit The [Retrofit] instance used to create the service.
     * @return An instance of [RickMortyApiService].
     */
    @Provides
    @Singleton
    fun provideRickMortyApiService(retrofit: Retrofit): RickMortyApiService {
        return retrofit.create(RickMortyApiService::class.java)
    }

    private const val BASE_URL = "https://rickandmortyapi.com/api/"
}