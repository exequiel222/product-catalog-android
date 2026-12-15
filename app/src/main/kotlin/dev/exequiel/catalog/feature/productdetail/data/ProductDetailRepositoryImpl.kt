package dev.exequiel.catalog.feature.productdetail.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.feature.productdetail.data.mapper.toDomain
import dev.exequiel.catalog.feature.productdetail.data.remote.ProductDetailApi
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository

/** Pide el producto cada vez que se abre el detalle: no guarda nada en memoria. */
class ProductDetailRepositoryImpl(
    private val api: ProductDetailApi,
) : ProductDetailRepository {

    override suspend fun getProductDetail(productId: Int): ProductDetailModel =
        safeCall { api.getProductDetail(productId).toDomain() }
}
