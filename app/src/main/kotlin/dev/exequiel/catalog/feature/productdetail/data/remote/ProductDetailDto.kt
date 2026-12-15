package dev.exequiel.catalog.feature.productdetail.data.remote

import kotlinx.serialization.Serializable

/** Un producto tal como lo devuelve la API en `products/{id}`. */
@Serializable
data class ProductDetailDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
)
