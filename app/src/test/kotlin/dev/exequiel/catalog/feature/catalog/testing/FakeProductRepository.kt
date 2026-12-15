package dev.exequiel.catalog.feature.catalog.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository

/** Repositorio en memoria. Con [error] distinto de null, cada llamada falla con ese error. */
class FakeProductRepository(
    var products: List<ProductModel> = ProductSamples.all,
    var error: AppError? = null,
) : ProductRepository {

    override suspend fun getProducts(): List<ProductModel> {
        error?.let { throw AppException(it) }
        return products
    }

    override suspend fun getProduct(id: Int): ProductModel {
        error?.let { throw AppException(it) }
        return products.find { it.id == id } ?: throw AppException(AppError.NotFound)
    }
}
