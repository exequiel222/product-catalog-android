package dev.exequiel.catalog.feature.cart.presentation.ui

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.domain.model.CartItemModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

/** Datos de ejemplo para las previews de Compose. */
internal object CartPreviewData {
    val cart = CartModel(
        listOf(
            CartItemModel(
                product = ProductModel(
                    id = 1,
                    title = "Mochila urbana con compartimento para notebook",
                    description = "",
                    price = MoneyModel.of(181_967.25, CurrencyModel.ARS),
                    category = CategoryModel("men's clothing"),
                    imageUrl = "",
                ),
                quantity = 1,
            ),
            CartItemModel(
                product = ProductModel(
                    id = 2,
                    title = "Anillo de plata",
                    description = "",
                    price = MoneyModel.of(18_188.45, CurrencyModel.ARS),
                    category = CategoryModel("jewelery"),
                    imageUrl = "",
                ),
                quantity = 3,
            ),
        ),
    )
}
