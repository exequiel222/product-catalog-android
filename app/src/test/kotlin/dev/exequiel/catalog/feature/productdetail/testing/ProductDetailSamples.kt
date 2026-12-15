package dev.exequiel.catalog.feature.productdetail.testing

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

/** Productos como los trae el repositorio: con el precio en dólares. */
object ProductDetailSamples {
    val monitor = ProductDetailModel(
        id = 1,
        title = "Samsung Monitor",
        description = "27 inch monitor",
        price = MoneyModel(99900, CurrencyModel.USD),
        category = CategoryModel("electronics"),
        imageUrl = "https://example.com/monitor.png",
    )
    val ring = ProductDetailModel(
        id = 2,
        title = "Silver Ring",
        description = "925 silver ring",
        price = MoneyModel(1099, CurrencyModel.USD),
        category = CategoryModel("jewelery"),
        imageUrl = "https://example.com/ring.png",
    )

    val all = listOf(monitor, ring)
}

/** El producto como lo devuelve el caso de uso: en pesos, con la cotización del fake. */
fun ProductDetailModel.inArs(): ProductDetailModel = convertedWith(FakeExchangeRateRepository.USD_TO_ARS)
