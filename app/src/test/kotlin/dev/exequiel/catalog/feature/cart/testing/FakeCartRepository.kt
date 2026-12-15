package dev.exequiel.catalog.feature.cart.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/**
 * Carrito en memoria con la misma regla que el real: una cantidad que llega a
 * cero saca el producto. Con [error] distinto de null, cada llamada falla con ese
 * error (observar falla al suscribirse).
 */
class FakeCartRepository(
    initialQuantities: Map<Int, Int> = emptyMap(),
    var error: AppError? = null,
) : CartRepository {

    val quantities = MutableStateFlow(initialQuantities)

    override fun observeQuantities(): Flow<Map<Int, Int>> = flow {
        failIfNeeded()
        emitAll(quantities)
    }

    override suspend fun updateQuantity(productId: Int, delta: Int) {
        failIfNeeded()
        quantities.update { current ->
            val quantity = (current[productId] ?: 0) + delta
            if (quantity > 0) current + (productId to quantity) else current - productId
        }
    }

    override suspend fun deleteItem(productId: Int) {
        failIfNeeded()
        quantities.update { it - productId }
    }

    override suspend fun deleteAll() {
        failIfNeeded()
        quantities.value = emptyMap()
    }

    private fun failIfNeeded() {
        error?.let { throw AppException(it) }
    }
}
