package dev.exequiel.catalog

import android.app.Application
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.di.appModules
import dev.exequiel.catalog.feature.exchangerate.domain.usecase.RefreshExchangeRateUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProductCatalogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@ProductCatalogApplication)
            modules(appModules)
        }.koin

        // La cotización se baja apenas arranca la app y queda guardada: cuando el
        // catálogo la pida, ya está. Si falla, se usa la última conocida.
        val refreshExchangeRate = koin.get<RefreshExchangeRateUseCase>()
        koin.get<CoroutineScope>().launch { refreshExchangeRate() }
    }
}
