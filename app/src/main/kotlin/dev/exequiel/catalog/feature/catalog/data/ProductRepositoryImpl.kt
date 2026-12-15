package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.fetchWithLastKnown
import dev.exequiel.catalog.feature.catalog.data.local.ProductDao
import dev.exequiel.catalog.feature.catalog.data.local.ProductEntity
import dev.exequiel.catalog.feature.catalog.data.mapper.toDomain
import dev.exequiel.catalog.feature.catalog.data.mapper.toEntity
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

/**
 * El listado, siempre recién bajado de la API y guardado en Room. Sin conexión
 * devuelve el último que se bajó, con la estrategia de toda la app
 * ([fetchWithLastKnown]).
 */
class ProductRepositoryImpl(
    private val api: ProductApi,
    private val dao: ProductDao,
) : ProductRepository {

    override suspend fun getProducts(): List<ProductModel> = fetchWithLastKnown(
        fetch = { api.getProducts().map(ProductDto::toDomain) },
        save = { products -> dao.replaceAll(products.mapIndexed { position, product -> product.toEntity(position) }) },
        // Una tabla vacía es que nunca se bajó: cuenta como no tener nada guardado.
        loadLastKnown = { dao.getAll().map(ProductEntity::toDomain).ifEmpty { null } },
    )
}
