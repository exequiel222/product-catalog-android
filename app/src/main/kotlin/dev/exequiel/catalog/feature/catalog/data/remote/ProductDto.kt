package dev.exequiel.catalog.feature.catalog.data.remote

import kotlinx.serialization.Serializable

/** Un producto tal como lo devuelve la API. */
@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
)
