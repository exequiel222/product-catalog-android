package dev.exequiel.catalog.feature.cart.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * El carrito guardado en el teléfono. Guarda sólo lo que decidió el usuario (qué
 * producto y cuántas unidades); precio, título y foto salen del catálogo.
 */
interface CartRepository {
    /** Unidades por id de producto. Emite al suscribirse y con cada cambio. */
    fun observeQuantities(): Flow<Map<Int, Int>>

    /**
     * Suma [delta] unidades al producto, o las resta si es negativo. Si la cantidad
     * llega a cero, el producto sale del carrito. Es atómico: dos toques seguidos
     * suman dos.
     */
    suspend fun updateQuantity(productId: Int, delta: Int)

    suspend fun deleteItem(productId: Int)

    suspend fun deleteAll()
}
