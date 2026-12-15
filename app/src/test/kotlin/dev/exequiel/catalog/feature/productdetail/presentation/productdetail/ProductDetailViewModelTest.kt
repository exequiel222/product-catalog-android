package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartQuantitiesUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.cart.testing.FakeCartRepository
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.feature.productdetail.domain.usecase.GetProductDetailUseCase
import dev.exequiel.catalog.feature.productdetail.testing.FakeProductDetailRepository
import dev.exequiel.catalog.feature.productdetail.testing.ProductDetailSamples
import dev.exequiel.catalog.feature.productdetail.testing.inArs
import dev.exequiel.catalog.testing.MainDispatcherRule
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductDetailRepository()
    private val cartRepository = FakeCartRepository()

    private fun createViewModel(productId: Int) = ProductDetailViewModel(
        productId = productId,
        getProductDetail = GetProductDetailUseCase(repository, FakeExchangeRateRepository()),
        observeCartQuantities = ObserveCartQuantitiesUseCase(cartRepository),
        addToCart = AddToCartUseCase(cartRepository),
        removeFromCart = RemoveFromCartUseCase(cartRepository),
    )

    @Test
    fun `loads the product of the route`() = runTest {
        val viewModel = createViewModel(ProductDetailSamples.ring.id)
        advanceUntilIdle()

        assertEquals(ContentState.Content(ProductDetailSamples.ring.inArs()), viewModel.state.value.product)
    }

    @Test
    fun `an unknown product shows not found`() = runTest {
        val viewModel = createViewModel(productId = 999)
        advanceUntilIdle()

        assertEquals(ContentState.Error(AppError.NotFound), viewModel.state.value.product)
    }

    @Test
    fun `retrying after a failure loads the product`() = runTest {
        repository.error = AppError.Server(503)
        val viewModel = createViewModel(ProductDetailSamples.monitor.id)
        advanceUntilIdle()

        repository.error = null
        viewModel.onIntent(ProductDetailIntent.RetryClicked)
        advanceUntilIdle()

        assertEquals(ContentState.Content(ProductDetailSamples.monitor.inArs()), viewModel.state.value.product)
    }

    @Test
    fun `back goes back`() = runTest {
        val viewModel = createViewModel(ProductDetailSamples.ring.id)

        viewModel.effects.test {
            viewModel.onIntent(ProductDetailIntent.BackClicked)

            assertEquals(ProductDetailEffect.GoBack, awaitItem())
        }
    }

    @Test
    fun `adding and removing change the quantity of this product and the cart counter`() = runTest {
        cartRepository.quantities.value = mapOf(ProductDetailSamples.monitor.id to 1)
        val viewModel = createViewModel(ProductDetailSamples.ring.id)
        advanceUntilIdle()
        assertEquals(0, viewModel.state.value.quantityInCart)

        viewModel.onIntent(ProductDetailIntent.AddToCartClicked)
        viewModel.onIntent(ProductDetailIntent.AddToCartClicked)
        advanceUntilIdle()
        assertEquals(2, viewModel.state.value.quantityInCart)
        assertEquals(3, viewModel.state.value.cartItemCount)

        viewModel.onIntent(ProductDetailIntent.RemoveFromCartClicked)
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.quantityInCart)
        assertEquals(mapOf(ProductDetailSamples.monitor.id to 1, ProductDetailSamples.ring.id to 1), cartRepository.quantities.value)
    }

    @Test
    fun `changes made in the cart reach the detail`() = runTest {
        val viewModel = createViewModel(ProductDetailSamples.ring.id)
        advanceUntilIdle()

        cartRepository.quantities.value = mapOf(ProductDetailSamples.ring.id to 4)
        advanceUntilIdle()

        assertEquals(4, viewModel.state.value.quantityInCart)
    }

    @Test
    fun `a cart change that cannot be saved shows an error`() = runTest {
        val viewModel = createViewModel(ProductDetailSamples.ring.id)
        advanceUntilIdle()
        cartRepository.error = AppError.Unknown(IllegalStateException("disk full"))

        viewModel.effects.test {
            viewModel.onIntent(ProductDetailIntent.AddToCartClicked)

            assertEquals(ProductDetailEffect.ShowError(cartRepository.error!!), awaitItem())
        }
    }

    @Test
    fun `clicking the cart opens it`() = runTest {
        val viewModel = createViewModel(ProductDetailSamples.ring.id)

        viewModel.effects.test {
            viewModel.onIntent(ProductDetailIntent.CartClicked)

            assertEquals(ProductDetailEffect.OpenCart, awaitItem())
        }
    }

    @Test
    fun `a second retry discards the first one, still waiting`() = runTest {
        repository.error = AppError.Network
        val viewModel = createViewModel(ProductDetailSamples.monitor.id)
        advanceUntilIdle()

        // Todavía sin conexión: el primer reintento tarda en fallar.
        repository.responseDelay = 10.seconds
        viewModel.onIntent(ProductDetailIntent.RetryClicked)
        runCurrent()
        // Vuelve la conexión y el usuario reintenta otra vez.
        repository.error = null
        repository.responseDelay = Duration.ZERO
        viewModel.onIntent(ProductDetailIntent.RetryClicked)
        advanceUntilIdle()

        assertEquals(ContentState.Content(ProductDetailSamples.monitor.inArs()), viewModel.state.value.product)
    }

    @Test
    fun `if the cart cannot be read, the error is shown and the product too`() = runTest {
        cartRepository.error = AppError.Unknown(IllegalStateException("database locked"))
        val viewModel = createViewModel(ProductDetailSamples.monitor.id)

        viewModel.effects.test {
            assertEquals(ProductDetailEffect.ShowError(cartRepository.error!!), awaitItem())
        }
        assertEquals(ContentState.Content(ProductDetailSamples.monitor.inArs()), viewModel.state.value.product)
    }
}
