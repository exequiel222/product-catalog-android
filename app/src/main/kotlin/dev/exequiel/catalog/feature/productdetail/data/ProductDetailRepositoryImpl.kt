package dev.exequiel.catalog.feature.productdetail.data

import dev.exequiel.catalog.core.data.fetchWithLastKnown
import dev.exequiel.catalog.feature.productdetail.data.local.ProductDetailDao
import dev.exequiel.catalog.feature.productdetail.data.mapper.toDomain
import dev.exequiel.catalog.feature.productdetail.data.mapper.toEntity
import dev.exequiel.catalog.feature.productdetail.data.remote.ProductDetailApi
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository

/**
 * El detalle, siempre recién bajado de la API y guardado en Room. Sin conexión
 * devuelve el último que se bajó de ese producto, con la estrategia de toda la
 * app ([fetchWithLastKnown]): un producto que nunca se abrió con conexión no
 * tiene detalle guardado.
 */
class ProductDetailRepositoryImpl(
    private val api: ProductDetailApi,
    private val dao: ProductDetailDao,
) : ProductDetailRepository {

    override suspend fun getProductDetail(productId: Int): ProductDetailModel = fetchWithLastKnown(
        fetch = { api.getProductDetail(productId).toDomain() },
        save = { productDetail -> dao.upsert(productDetail.toEntity()) },
        loadLastKnown = { dao.get(productId)?.toDomain() },
    )
}
