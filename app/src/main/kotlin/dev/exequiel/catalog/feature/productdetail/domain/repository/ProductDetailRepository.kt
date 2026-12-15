package dev.exequiel.catalog.feature.productdetail.domain.repository

import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

/** El detalle de un producto. Tira [AppException] cuando falla. */
interface ProductDetailRepository {
    suspend fun getProductDetail(productId: Int): ProductDetailModel
}
