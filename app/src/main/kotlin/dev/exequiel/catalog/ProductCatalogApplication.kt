package dev.exequiel.catalog

import android.app.Application
import dev.exequiel.catalog.core.di.coreModule
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.database.databaseModule
import dev.exequiel.catalog.feature.cart.di.cartModule
import dev.exequiel.catalog.feature.catalog.di.catalogModule
import dev.exequiel.catalog.feature.exchangerate.di.exchangeRateModule
import dev.exequiel.catalog.feature.exchangerate.domain.usecase.RefreshExchangeRateUseCase
import dev.exequiel.catalog.feature.productdetail.di.productDetailModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProductCatalogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@ProductCatalogApplication)
            modules(coreModule, databaseModule, exchangeRateModule, catalogModule, productDetailModule, cartModule)
        }.koin

        // La cotización se baja apenas arranca la app y queda guardada: cuando el
        // catálogo la pida, ya está. Si falla, se usa la última conocida.
        val refreshExchangeRate = koin.get<RefreshExchangeRateUseCase>()
        koin.get<CoroutineScope>().launch { refreshExchangeRate() }
    }
}
