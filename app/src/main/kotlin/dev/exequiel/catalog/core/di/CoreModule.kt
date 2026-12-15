package dev.exequiel.catalog.core.di

import dev.exequiel.catalog.BuildConfig
import dev.exequiel.catalog.core.data.network.createRetrofit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

private const val API_BASE_URL = "https://fakestoreapi.com/"

val coreModule = module {
    single {
        OkHttpClient.Builder()
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
                }
            }
            .build()
    }
    single { createRetrofit(baseUrl = API_BASE_URL, client = get()) }
}
