package dev.exequiel.catalog.feature.productdetail.presentation.ui

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

/** Datos de ejemplo para las previews de Compose. */
internal object ProductDetailPreviewData {
    val product = ProductDetailModel(
        id = 1,
        title = "Mochila urbana con compartimento para notebook",
        description = "Mochila resistente al agua con espacio para una notebook de 15 pulgadas.",
        price = MoneyModel.of(181_967.25, CurrencyModel.ARS),
        category = CategoryModel("men's clothing"),
        imageUrl = "",
    )
}
