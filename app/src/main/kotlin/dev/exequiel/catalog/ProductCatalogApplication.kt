package dev.exequiel.catalog

import android.app.Application
import dev.exequiel.catalog.core.di.coreModule
import dev.exequiel.catalog.feature.catalog.di.catalogModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProductCatalogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ProductCatalogApplication)
            modules(coreModule, catalogModule)
        }
    }
}
