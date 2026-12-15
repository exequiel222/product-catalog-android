package dev.exequiel.catalog.feature.productdetail.domain.model

import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel

/**
 * Un producto tal como lo muestra el detalle. Es de esta feature y no reusa el
 * ProductDetailModel del catálogo: cada pantalla trae lo que necesita, y el detalle
 * puede crecer sin tocar el listado. [price] lleva su moneda: el repositorio lo
 * trae en dólares y el caso de uso lo convierte a pesos.
 */
data class ProductDetailModel(
    val id: Int,
    val title: String,
    val description: String,
    val price: MoneyModel,
    val category: CategoryModel,
    val imageUrl: String,
) {
    /** El mismo producto con el precio convertido con [rate]. */
    fun convertedWith(rate: ExchangeRateModel): ProductDetailModel = copy(price = rate.convert(price))
}
