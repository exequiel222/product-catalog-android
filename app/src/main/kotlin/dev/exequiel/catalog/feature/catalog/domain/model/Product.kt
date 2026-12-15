package dev.exequiel.catalog.feature.catalog.domain.model

import dev.exequiel.catalog.core.domain.model.Money

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Money,
    val category: Category,
    val imageUrl: String,
)

/** Las categorías presentes en estos productos, sin repetir y en orden alfabético. */
fun List<Product>.categories(): List<Category> =
    map { it.category }.distinct().sortedBy { it.name }
