package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository

/** Saca el producto del carrito con todas sus unidades (params: su id). */
class DeleteCartItemUseCase(
    private val cartRepository: CartRepository,
) : BaseUseCase<Int, Unit>() {

    override suspend fun execute(params: Int) = cartRepository.deleteItem(productId = params)
}
