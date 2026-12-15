package dev.exequiel.catalog.feature.productdetail.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository
import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria. Con [error] distinto de null, cada pedido falla con ese
 * error; con [responseDelay], la respuesta tarda en llegar.
 */
class FakeProductDetailRepository(
    var products: List<ProductDetailModel> = ProductDetailSamples.all,
    var error: AppError? = null,
    var responseDelay: Duration = Duration.ZERO,
) : ProductDetailRepository {

    override suspend fun getProductDetail(productId: Int): ProductDetailModel {
        // Responde según cómo estaba todo al pedir, aunque la respuesta tarde.
        val failure = error
        delay(responseDelay)
        failure?.let { throw AppException(it) }
        return products.find { it.id == productId } ?: throw AppException(AppError.NotFound)
    }
}
