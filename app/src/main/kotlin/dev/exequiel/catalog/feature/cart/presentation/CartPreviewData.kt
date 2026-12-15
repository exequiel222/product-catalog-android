package dev.exequiel.catalog.feature.cart.presentation

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.cart.domain.model.Cart
import dev.exequiel.catalog.feature.cart.domain.model.CartItem
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product

/** Datos de ejemplo para las previews de Compose. */
internal object CartPreviewData {
    val cart = Cart(
        listOf(
            CartItem(
                product = Product(
                    id = 1,
                    title = "Mochila urbana con compartimento para notebook",
                    description = "",
                    price = Money.of(181_967.25, Currency.ARS),
                    category = Category("men's clothing"),
                    imageUrl = "",
                ),
                quantity = 1,
            ),
            CartItem(
                product = Product(
                    id = 2,
                    title = "Anillo de plata",
                    description = "",
                    price = Money.of(18_188.45, Currency.ARS),
                    category = Category("jewelery"),
                    imageUrl = "",
                ),
                quantity = 3,
            ),
        ),
    )
}
