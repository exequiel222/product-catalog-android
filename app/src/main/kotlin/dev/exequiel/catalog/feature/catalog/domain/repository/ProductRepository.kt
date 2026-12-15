package dev.exequiel.catalog.feature.catalog.domain.repository

import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.catalog.domain.model.Product

/** Los productos del catálogo. Los métodos tiran [AppException] cuando fallan. */
interface ProductRepository {
    suspend fun getProducts(): List<Product>

    suspend fun getProduct(id: Int): Product
}
