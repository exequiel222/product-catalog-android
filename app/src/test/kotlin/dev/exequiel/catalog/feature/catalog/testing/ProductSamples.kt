package dev.exequiel.catalog.feature.catalog.testing

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository

/** Productos como los trae el repositorio: con el precio en dólares. */
object ProductSamples {
    val electronics = CategoryModel("electronics")
    val jewelery = CategoryModel("jewelery")

    val monitor = ProductModel(
        id = 1,
        title = "Samsung Monitor",
        description = "27 inch monitor",
        price = MoneyModel(99900, CurrencyModel.USD),
        category = electronics,
        imageUrl = "https://example.com/monitor.png",
    )
    val ring = ProductModel(
        id = 2,
        title = "Silver Ring",
        description = "925 silver ring",
        price = MoneyModel(1099, CurrencyModel.USD),
        category = jewelery,
        imageUrl = "https://example.com/ring.png",
    )
    val hardDrive = ProductModel(
        id = 3,
        title = "WD External Hard Drive",
        description = "2TB USB 3.0",
        price = MoneyModel(6400, CurrencyModel.USD),
        category = electronics,
        imageUrl = "https://example.com/drive.png",
    )

    val all = listOf(monitor, ring, hardDrive)
}

/** El producto como lo devuelven los casos de uso: en pesos, con la cotización del fake. */
fun ProductModel.inArs(): ProductModel = convertedWith(FakeExchangeRateRepository.USD_TO_ARS)
