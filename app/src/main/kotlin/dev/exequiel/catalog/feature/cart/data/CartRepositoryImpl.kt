package dev.exequiel.catalog.feature.cart.data

import dev.exequiel.catalog.feature.cart.data.local.CartDao
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * El carrito en Room. No usa safeCall: ese traduce errores de red, y si la base
 * falla, la base del caso de uso lo convierte en AppError.Unknown.
 */
class CartRepositoryImpl(
    private val dao: CartDao,
) : CartRepository {

    override fun observeQuantities(): Flow<Map<Int, Int>> =
        dao.observeAll().map { items -> items.associate { it.productId to it.quantity } }

    override suspend fun updateQuantity(productId: Int, delta: Int) = dao.updateQuantity(productId, delta)

    override suspend fun deleteItem(productId: Int) = dao.delete(productId)

    override suspend fun deleteAll() = dao.deleteAll()
}
