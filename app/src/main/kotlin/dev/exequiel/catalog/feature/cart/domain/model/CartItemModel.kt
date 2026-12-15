package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

/** Un producto del carrito y cuántas unidades lleva. */
data class CartItemModel(val product: ProductModel, val quantity: Int) {

    init {
        // Un producto con cero unidades no está en el carrito: sale en lugar de quedar en 0.
        require(quantity > 0) { "La cantidad tiene que ser positiva: $quantity" }
    }

    val subtotal: MoneyModel get() = product.price * quantity
}
