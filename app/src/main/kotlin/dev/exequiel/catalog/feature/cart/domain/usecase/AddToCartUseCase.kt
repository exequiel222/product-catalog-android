package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository

/** Suma una unidad del producto (params: su id). Si no estaba, lo agrega. */
class AddToCartUseCase(
    private val cartRepository: CartRepository,
) : BaseUseCase<Int, Unit>() {

    override suspend fun execute(params: Int) = cartRepository.updateQuantity(productId = params, delta = 1)
}
