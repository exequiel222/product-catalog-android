package dev.exequiel.catalog.feature.catalog.domain.model

import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel

/**
 * Un producto del catálogo. [price] lleva su moneda: el repositorio lo trae en
 * dólares, como la API, y los casos de uso lo convierten a pesos.
 */
data class ProductModel(
    val id: Int,
    val title: String,
    val description: String,
    val price: MoneyModel,
    val category: CategoryModel,
    val imageUrl: String,
) {
    /** El mismo producto con el precio convertido con [rate]. */
    fun convertedWith(rate: ExchangeRateModel): ProductModel = copy(price = rate.convert(price))
}

/** Las categorías presentes en estos productos, sin repetir y en orden alfabético. */
fun List<ProductModel>.categories(): List<CategoryModel> =
    map { it.category }.distinct().sortedBy { it.name }
