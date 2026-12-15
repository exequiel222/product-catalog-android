package dev.exequiel.catalog.feature.productdetail.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository

/** Repositorio en memoria. Con [error] distinto de null, cada pedido falla con ese error. */
class FakeProductDetailRepository(
    var products: List<ProductDetailModel> = ProductDetailSamples.all,
    var error: AppError? = null,
) : ProductDetailRepository {

    override suspend fun getProductDetail(productId: Int): ProductDetailModel {
        error?.let { throw AppException(it) }
        return products.find { it.id == productId } ?: throw AppException(AppError.NotFound)
    }
}
