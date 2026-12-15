package dev.exequiel.catalog

import android.app.Application
import android.content.Context
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.di.appModules
import dev.exequiel.catalog.feature.exchangerate.domain.usecase.RefreshExchangeRateUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.RestoreThemeModeUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.dsl.module

class ProductCatalogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // El Context de la app es lo único que Koin recibe de Android: se registra
        // como un single común, sin el paquete koin-android (que trae AppCompat y
        // Fragment, que la app no usa).
        val applicationModule = module { single<Context> { this@ProductCatalogApplication } }
        val koin = startKoin {
            modules(applicationModule + appModules)
        }.koin

        // El modo claro u oscuro elegido se aplica antes de que se cree la Activity:
        // así arranca ya con esos colores, sin un cambio a la vista. Es una lectura
        // chica de DataStore, la única que bloquea el arranque.
        val restoreThemeMode = koin.get<RestoreThemeModeUseCase>()
        runBlocking { restoreThemeMode() }

        // La cotización se baja apenas arranca la app y queda guardada: cuando el
        // catálogo la pida, ya está. Si falla, se usa la última conocida.
        val refreshExchangeRate = koin.get<RefreshExchangeRateUseCase>()
        koin.get<CoroutineScope>().launch { refreshExchangeRate() }
    }
}
