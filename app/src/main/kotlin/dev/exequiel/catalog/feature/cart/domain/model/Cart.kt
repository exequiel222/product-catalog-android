package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.domain.model.Product

/** El carrito con sus productos completos, listo para mostrar y sumar. */
data class Cart(val items: List<CartItem>) {

    val isEmpty: Boolean get() = items.isEmpty()

    /** Unidades en total: dos remeras y un anillo son 3. */
    val totalQuantity: Int get() = items.sumOf { it.quantity }

    /** La suma de los subtotales. Vacío es cero pesos, la moneda en la que se muestra todo. */
    val total: Money
        get() = items.map { it.subtotal }.reduceOrNull(Money::plus) ?: Money.zero(Currency.ARS)

    companion object {
        /**
         * Arma el carrito con los productos del catálogo y las cantidades guardadas
         * (por id de producto). Respeta el orden del catálogo, y un id que ya no
         * está en el catálogo se ignora.
         */
        fun of(products: List<Product>, quantities: Map<Int, Int>): Cart =
            Cart(products.mapNotNull { product -> quantities[product.id]?.let { CartItem(product, it) } })
    }
}
