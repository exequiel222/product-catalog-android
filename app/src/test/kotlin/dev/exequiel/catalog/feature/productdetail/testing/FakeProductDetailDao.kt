package dev.exequiel.catalog.feature.productdetail.testing

import dev.exequiel.catalog.feature.productdetail.data.local.ProductDetailDao
import dev.exequiel.catalog.feature.productdetail.data.local.ProductDetailEntity

/** La tabla en memoria, con la misma clave que la real: el id del producto. */
class FakeProductDetailDao : ProductDetailDao {

    val productDetails = mutableMapOf<Int, ProductDetailEntity>()

    override suspend fun get(productId: Int): ProductDetailEntity? = productDetails[productId]

    override suspend fun upsert(productDetail: ProductDetailEntity) {
        productDetails[productDetail.id] = productDetail
    }
}
