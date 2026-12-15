package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository

/** Vacía el carrito. */
class ClearCartUseCase(
    private val cartRepository: CartRepository,
) : BaseUseCase<Unit, Unit>() {

    override suspend fun execute(params: Unit) = cartRepository.deleteAll()
}
