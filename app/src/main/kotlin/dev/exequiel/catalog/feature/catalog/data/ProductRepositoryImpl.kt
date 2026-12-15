package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.feature.catalog.data.mapper.toDomain
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

/**
 * El listado, siempre recién bajado de la API: sin caché, cada pantalla que lo
 * pide ve los productos y precios del momento.
 */
class ProductRepositoryImpl(
    private val api: ProductApi,
) : ProductRepository {

    override suspend fun getProducts(): List<ProductModel> =
        safeCall { api.getProducts().map(ProductDto::toDomain) }
}
