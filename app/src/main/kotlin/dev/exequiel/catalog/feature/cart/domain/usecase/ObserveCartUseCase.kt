package dev.exequiel.catalog.feature.cart.domain.usecase

import dev.exequiel.catalog.core.domain.BaseFlowUseCase
import dev.exequiel.catalog.core.domain.getOrThrow
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.domain.repository.CartRepository
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * El carrito completo, con los precios en pesos. Emite de nuevo con cada cambio
 * de cantidades.
 *
 * Los productos salen de [GetProductsUseCase], así el carrito muestra los mismos
 * precios que el listado.
 */
class ObserveCartUseCase(
    private val getProducts: GetProductsUseCase,
    private val cartRepository: CartRepository,
) : BaseFlowUseCase<Unit, CartModel>() {

    override fun execute(params: Unit): Flow<CartModel> = flow {
        val products = getProducts().getOrThrow()
        emitAll(cartRepository.observeQuantities().map { quantities -> CartModel.of(products, quantities) })
    }
}
