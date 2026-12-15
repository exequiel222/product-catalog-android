package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseFlowUseCase
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow

/**
 * Unidades en el carrito por id de producto. Es lo que necesita el listado para
 * mostrar los controles: no pide nada a la red.
 */
class ObserveCartQuantitiesUseCase(
    private val cartRepository: CartRepository,
) : BaseFlowUseCase<Unit, Map<Int, Int>>() {

    override fun execute(params: Unit): Flow<Map<Int, Int>> = cartRepository.observeQuantities()
}
