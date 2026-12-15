package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.feature.catalog.data.mapper.toDomain
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.data.remote.ProductDto
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * El listado se pide una vez y queda en memoria mientras viva la app: lo usan el
 * catálogo y el carrito, y abrir el carrito no vuelve a bajarlo. Si la API falla
 * no se guarda nada, y el próximo pedido vuelve a intentar.
 */
class ProductRepositoryImpl(
    private val api: ProductApi,
) : ProductRepository {

    // Si el catálogo y el carrito lo piden a la vez, el segundo espera al primero.
    private val mutex = Mutex()
    private var cachedProducts: List<ProductModel>? = null

    override suspend fun getProducts(): List<ProductModel> = mutex.withLock {
        cachedProducts
            ?: safeCall { api.getProducts().map(ProductDto::toDomain) }.also { cachedProducts = it }
    }

    override suspend fun getProduct(id: Int): ProductModel =
        safeCall { api.getProduct(id).toDomain() }
}
