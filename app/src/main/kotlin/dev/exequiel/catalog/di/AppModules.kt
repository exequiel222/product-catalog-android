package dev.exequiel.catalog.di

import dev.exequiel.catalog.core.di.coreModule
import dev.exequiel.catalog.database.databaseModule
import dev.exequiel.catalog.feature.cart.di.cartModule
import dev.exequiel.catalog.feature.catalog.di.catalogModule
import dev.exequiel.catalog.feature.exchangerate.di.exchangeRateModule
import dev.exequiel.catalog.feature.productdetail.di.productDetailModule
import dev.exequiel.catalog.feature.settings.di.settingsModule

/**
 * Todos los módulos de Koin de la app. Una sola lista para la Application y para
 * el test que verifica que cada dependencia tiene su definición.
 */
val appModules = listOf(coreModule, databaseModule, exchangeRateModule, catalogModule, productDetailModule, cartModule, settingsModule)
