package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.domain.model.Product

/** Un producto del carrito y cuántas unidades lleva. */
data class CartItem(val product: Product, val quantity: Int) {

    init {
        // Un producto con cero unidades no está en el carrito: sale en lugar de quedar en 0.
        require(quantity > 0) { "La cantidad tiene que ser positiva: $quantity" }
    }

    val subtotal: Money get() = product.price * quantity
}
