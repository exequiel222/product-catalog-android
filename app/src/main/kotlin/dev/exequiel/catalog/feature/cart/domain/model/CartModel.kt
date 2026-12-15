package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

/** El carrito con sus productos completos, listo para mostrar y sumar. */
data class CartModel(val items: List<CartItemModel>) {

    val isEmpty: Boolean get() = items.isEmpty()

    /** Unidades en total: dos remeras y un anillo son 3. */
    val totalQuantity: Int get() = items.sumOf { it.quantity }

    /** La suma de los subtotales. Vacío es cero pesos, la moneda en la que se muestra todo. */
    val total: MoneyModel
        get() = items.map { it.subtotal }.reduceOrNull(MoneyModel::plus) ?: MoneyModel.zero(CurrencyModel.ARS)

    companion object {
        /**
         * Arma el carrito con los productos del catálogo y las cantidades guardadas
         * (por id de producto). Respeta el orden del catálogo, y un id que ya no
         * está en el catálogo se ignora.
         */
        fun of(products: List<ProductModel>, quantities: Map<Int, Int>): CartModel =
            CartModel(products.mapNotNull { product -> quantities[product.id]?.let { CartItemModel(product, it) } })
    }
}
