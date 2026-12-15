package dev.exequiel.catalog.feature.cart.domain.usecase

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.domain.model.CartItemModel
import dev.exequiel.catalog.feature.cart.testing.FakeCartRepository
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import dev.exequiel.catalog.feature.catalog.testing.FakeProductRepository
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.catalog.testing.inArs
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CartUseCasesTest {

    private val ring = ProductSamples.ring
    private val productRepository = FakeProductRepository()
    private val cartRepository = FakeCartRepository()

    private val observeCart = ObserveCartUseCase(
        getProducts = GetProductsUseCase(productRepository, FakeExchangeRateRepository()),
        cartRepository = cartRepository,
    )

    @Test
    fun `adding twice and removing once leaves one unit`() = runTest {
        AddToCartUseCase(cartRepository)(ring.id)
        AddToCartUseCase(cartRepository)(ring.id)
        RemoveFromCartUseCase(cartRepository)(ring.id)

        assertEquals(mapOf(ring.id to 1), cartRepository.quantities.value)
    }

    @Test
    fun `deleting an item removes all its units and clearing empties the cart`() = runTest {
        cartRepository.quantities.value = mapOf(ring.id to 3, ProductSamples.monitor.id to 1)

        DeleteCartItemUseCase(cartRepository)(ring.id)
        assertEquals(mapOf(ProductSamples.monitor.id to 1), cartRepository.quantities.value)

        ClearCartUseCase(cartRepository)()
        assertEquals(emptyMap<Int, Int>(), cartRepository.quantities.value)
    }

    @Test
    fun `a storage failure becomes a Failure`() = runTest {
        cartRepository.error = AppError.Unknown(IllegalStateException("disk full"))

        val result = AddToCartUseCase(cartRepository)(ring.id)

        assertEquals(DataResult.Failure(cartRepository.error!!), result)
    }

    @Test
    fun `the cart comes with prices in pesos and updates with each change`() = runTest {
        cartRepository.quantities.value = mapOf(ring.id to 2)

        observeCart().test {
            assertEquals(DataResult.Success(CartModel(listOf(CartItemModel(ring.inArs(), 2)))), awaitItem())

            AddToCartUseCase(cartRepository)(ring.id)

            assertEquals(DataResult.Success(CartModel(listOf(CartItemModel(ring.inArs(), 3)))), awaitItem())
        }
    }

    @Test
    fun `if the products cannot be loaded the cart fails with that error`() = runTest {
        productRepository.error = AppError.Network

        observeCart().test {
            assertEquals(DataResult.Failure(AppError.Network), awaitItem())
            awaitComplete()
        }
    }
}
