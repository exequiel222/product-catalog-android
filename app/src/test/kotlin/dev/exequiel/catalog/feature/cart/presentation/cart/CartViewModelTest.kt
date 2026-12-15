package dev.exequiel.catalog.feature.cart.presentation.cart

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.domain.model.CartItemModel
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ClearCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.DeleteCartItemUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.cart.testing.FakeCartRepository
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import dev.exequiel.catalog.feature.catalog.testing.FakeProductRepository
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.catalog.testing.inArs
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ring = ProductSamples.ring
    private val monitor = ProductSamples.monitor
    private val productRepository = FakeProductRepository()
    private val cartRepository = FakeCartRepository(initialQuantities = mapOf(ring.id to 2))

    private fun createViewModel() = CartViewModel(
        observeCart = ObserveCartUseCase(
            getProducts = GetProductsUseCase(productRepository, FakeExchangeRateRepository()),
            cartRepository = cartRepository,
        ),
        addToCart = AddToCartUseCase(cartRepository),
        removeFromCart = RemoveFromCartUseCase(cartRepository),
        deleteCartItem = DeleteCartItemUseCase(cartRepository),
        clearCart = ClearCartUseCase(cartRepository),
    )

    private fun cartOf(vararg items: CartItemModel) = ContentState.Content(CartModel(items.toList()))

    @Test
    fun `starts loading and then shows the cart in pesos`() = runTest {
        val viewModel = createViewModel()
        assertEquals(ContentState.Loading, viewModel.state.value.cart)

        advanceUntilIdle()

        assertEquals(cartOf(CartItemModel(ring.inArs(), 2)), viewModel.state.value.cart)
        assertTrue(viewModel.state.value.canClear)
    }

    @Test
    fun `an empty cart shows the empty state and cannot be cleared`() = runTest {
        cartRepository.quantities.value = emptyMap()

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ContentState.Empty, viewModel.state.value.cart)
        assertFalse(viewModel.state.value.canClear)
    }

    @Test
    fun `a failure shows the error and retrying recovers`() = runTest {
        productRepository.error = AppError.Network
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(ContentState.Error(AppError.Network), viewModel.state.value.cart)

        productRepository.error = null
        viewModel.onIntent(CartIntent.RetryClicked)
        advanceUntilIdle()

        assertEquals(cartOf(CartItemModel(ring.inArs(), 2)), viewModel.state.value.cart)
    }

    @Test
    fun `adding, removing and deleting update the cart`() = runTest {
        cartRepository.quantities.value = mapOf(monitor.id to 1, ring.id to 2)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(CartIntent.AddClicked(ring.id))
        advanceUntilIdle()
        assertEquals(cartOf(CartItemModel(monitor.inArs(), 1), CartItemModel(ring.inArs(), 3)), viewModel.state.value.cart)

        viewModel.onIntent(CartIntent.RemoveClicked(monitor.id))
        advanceUntilIdle()
        assertEquals(cartOf(CartItemModel(ring.inArs(), 3)), viewModel.state.value.cart)

        viewModel.onIntent(CartIntent.DeleteClicked(ring.id))
        advanceUntilIdle()
        assertEquals(ContentState.Empty, viewModel.state.value.cart)
    }

    @Test
    fun `clearing asks for confirmation first`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(CartIntent.ClearClicked)
        assertTrue(viewModel.state.value.isClearConfirmationVisible)

        viewModel.onIntent(CartIntent.ClearDismissed)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isClearConfirmationVisible)
        assertEquals(cartOf(CartItemModel(ring.inArs(), 2)), viewModel.state.value.cart)

        viewModel.onIntent(CartIntent.ClearClicked)
        viewModel.onIntent(CartIntent.ClearConfirmed)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isClearConfirmationVisible)
        assertEquals(ContentState.Empty, viewModel.state.value.cart)
    }

    @Test
    fun `a change that cannot be saved shows an error`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        val error = AppError.Unknown(IllegalStateException("disk full"))
        cartRepository.error = error

        viewModel.effects.test {
            viewModel.onIntent(CartIntent.AddClicked(ring.id))

            assertEquals(CartEffect.ShowError(error), awaitItem())
        }
    }

    @Test
    fun `back goes back`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(CartIntent.BackClicked)

            assertEquals(CartEffect.GoBack, awaitItem())
        }
    }
}
