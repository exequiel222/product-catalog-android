package dev.exequiel.catalog.feature.catalog.domain.model

import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRate

/**
 * Un producto del catálogo. [price] lleva su moneda: el repositorio lo trae en
 * dólares, como la API, y los casos de uso lo convierten a pesos.
 */
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Money,
    val category: Category,
    val imageUrl: String,
) {
    /** El mismo producto con el precio convertido con [rate]. */
    fun convertedWith(rate: ExchangeRate): Product = copy(price = rate.convert(price))
}

/** Las categorías presentes en estos productos, sin repetir y en orden alfabético. */
fun List<Product>.categories(): List<Category> =
    map { it.category }.distinct().sortedBy { it.name }
