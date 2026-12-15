package dev.exequiel.catalog.feature.catalog.testing

import dev.exequiel.catalog.feature.catalog.data.local.ProductDao
import dev.exequiel.catalog.feature.catalog.data.local.ProductEntity

/** La tabla en memoria, ordenada como la real: por la posición en el listado. */
class FakeProductDao : ProductDao {

    val products = mutableListOf<ProductEntity>()

    override suspend fun getAll(): List<ProductEntity> = products.sortedBy { it.position }

    override suspend fun deleteAll() {
        products.clear()
    }

    override suspend fun insertAll(products: List<ProductEntity>) {
        this.products += products
    }
}
