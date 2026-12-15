package dev.exequiel.catalog.core.di

import dev.exequiel.catalog.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

/**
 * Lo que comparten todas las features. El cliente HTTP es uno solo (comparte
 * conexiones y caché); cada feature arma su Retrofit con la URL base de su API.
 */
val coreModule = module {
    single {
        OkHttpClient.Builder()
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        }
                    )
                }
            }
            .build()
    }
}
