package dev.exequiel.catalog.feature.catalog.presentation.ui

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

/** Datos de ejemplo para las previews de Compose. */
internal object CatalogPreviewData {
    val products = listOf(
        ProductModel(
            id = 1,
            title = "Mochila urbana con compartimento para notebook",
            description = "Mochila resistente al agua con espacio para una notebook de 15 pulgadas.",
            price = MoneyModel.of(181_967.25, CurrencyModel.ARS),
            category = CategoryModel("men's clothing"),
            imageUrl = "",
        ),
        ProductModel(
            id = 2,
            title = "Anillo de plata",
            description = "Anillo de plata 925 con terminación pulida.",
            price = MoneyModel.of(18_188.45, CurrencyModel.ARS),
            category = CategoryModel("jewelery"),
            imageUrl = "",
        ),
        ProductModel(
            id = 3,
            title = "Monitor 27\" QHD",
            description = "Monitor de 27 pulgadas, resolución 2560 x 1440 y 75 Hz.",
            price = MoneyModel.of(1_653_345.0, CurrencyModel.ARS),
            category = CategoryModel("electronics"),
            imageUrl = "",
        ),
    )
}
