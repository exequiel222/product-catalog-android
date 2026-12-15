package dev.exequiel.catalog.core.di

import dev.exequiel.catalog.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

/**
 * Lo que comparten todas las features. El cliente HTTP es uno solo (comparte
 * conexiones y caché); cada feature arma su Retrofit con la URL base de su API.
 */
val coreModule = module {
    // El scope de la app: para trabajo que tiene que terminar aunque se cierre la
    // pantalla que lo pidió (guardar la cotización, por ejemplo). SupervisorJob:
    // si una tarea falla, no cancela a las demás.
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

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
