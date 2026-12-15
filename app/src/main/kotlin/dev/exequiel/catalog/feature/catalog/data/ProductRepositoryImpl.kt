package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.feature.catalog.data.mapper.toDomain
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val api: ProductApi,
) : ProductRepository {

    override suspend fun getProducts(): List<Product> =
        safeCall { api.getProducts().map(ProductDto::toDomain) }

    override suspend fun getProduct(id: Int): Product =
        safeCall { api.getProduct(id).toDomain() }
}
