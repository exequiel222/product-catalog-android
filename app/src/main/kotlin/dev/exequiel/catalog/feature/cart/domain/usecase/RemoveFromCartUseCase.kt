package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository

/** Resta una unidad del producto (params: su id). Si era la última, sale del carrito. */
class RemoveFromCartUseCase(
    private val cartRepository: CartRepository,
) : BaseUseCase<Int, Unit>() {

    override suspend fun execute(params: Int) = cartRepository.updateQuantity(productId = params, delta = -1)
}
