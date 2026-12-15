package dev.exequiel.catalog.feature.catalog.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria. Con [error] distinto de null, cada llamada falla con ese
 * error; con [responseDelay], la respuesta tarda en llegar.
 */
class FakeProductRepository(
    var products: List<ProductModel> = ProductSamples.all,
    var error: AppError? = null,
    var responseDelay: Duration = Duration.ZERO,
) : ProductRepository {

    override suspend fun getProducts(): List<ProductModel> {
        // Responde según cómo estaba todo al pedir, aunque la respuesta tarde.
        val failure = error
        delay(responseDelay)
        failure?.let { throw AppException(it) }
        return products
    }
}
