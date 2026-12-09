package com.hashemdeveloper.rickandmorty.core.di

import com.hashemdeveloper.rickandmorty.data.remote.RickMortyApiService
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Proxy

class NetworkModuleTesting {
    @Test
    fun provideOkHttpClient_returnsClientWithDefaultTimeouts() {
        val client = NetworkModule.provideOkHttpClient()

        assertNotNull(client)
        assertEquals(10_000, client.connectTimeoutMillis)
        assertEquals(10_000, client.readTimeoutMillis)
    }

    @Test
    fun provideRetrofit_usesRickAndMortyBaseUrlClientAndGson() {
        val client = OkHttpClient()

        val retrofit = NetworkModule.provideRetrofit(client)

        assertEquals("https://rickandmortyapi.com/api/", retrofit.baseUrl().toString())
        assertSame(client, retrofit.callFactory())
        assertTrue(retrofit.converterFactories().any { it is GsonConverterFactory })
    }

    @Test
    fun provideRickMortyApiService_createsServiceFromRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://example.com/")
            .build()

        val service = NetworkModule.provideRickMortyApiService(retrofit)

        assertNotNull(service)
        assertTrue(Proxy.isProxyClass(service.javaClass))
        assertTrue(service.javaClass.interfaces.contains(RickMortyApiService::class.java))
    }
}