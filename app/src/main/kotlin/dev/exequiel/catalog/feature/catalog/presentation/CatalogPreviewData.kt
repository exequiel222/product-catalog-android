package dev.exequiel.catalog.feature.catalog.presentation

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product

/** Datos de ejemplo para las previews de Compose. */
internal object CatalogPreviewData {
    val products = listOf(
        Product(
            id = 1,
            title = "Mochila urbana con compartimento para notebook",
            description = "Mochila resistente al agua con espacio para una notebook de 15 pulgadas.",
            price = Money.of(181_967.25, Currency.ARS),
            category = Category("men's clothing"),
            imageUrl = "",
        ),
        Product(
            id = 2,
            title = "Anillo de plata",
            description = "Anillo de plata 925 con terminación pulida.",
            price = Money.of(18_188.45, Currency.ARS),
            category = Category("jewelery"),
            imageUrl = "",
        ),
        Product(
            id = 3,
            title = "Monitor 27\" QHD",
            description = "Monitor de 27 pulgadas, resolución 2560 x 1440 y 75 Hz.",
            price = Money.of(1_653_345.0, Currency.ARS),
            category = Category("electronics"),
            imageUrl = "",
        ),
    )
}
