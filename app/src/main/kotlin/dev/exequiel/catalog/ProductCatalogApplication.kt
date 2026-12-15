package dev.exequiel.catalog

import android.app.Application
import dev.exequiel.catalog.core.di.coreModule
import dev.exequiel.catalog.database.databaseModule
import dev.exequiel.catalog.feature.cart.di.cartModule
import dev.exequiel.catalog.feature.catalog.di.catalogModule
import dev.exequiel.catalog.feature.exchangerate.di.exchangeRateModule
import dev.exequiel.catalog.feature.productdetail.di.productDetailModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProductCatalogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ProductCatalogApplication)
            modules(coreModule, databaseModule, exchangeRateModule, catalogModule, productDetailModule, cartModule)
        }
    }
}
