package dev.exequiel.catalog.feature.catalog.presentation.catalog

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartQuantitiesUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.cart.testing.FakeCartRepository
import dev.exequiel.catalog.feature.catalog.domain.model.ProductSortModel
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import dev.exequiel.catalog.feature.catalog.testing.FakeProductRepository
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.catalog.testing.inArs
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.testing.MainDispatcherRule
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()
    private val cartRepository = FakeCartRepository()

    private fun createViewModel() = CatalogViewModel(
        getProducts = GetProductsUseCase(repository, FakeExchangeRateRepository()),
        observeCartQuantities = ObserveCartQuantitiesUseCase(cartRepository),
        addToCart = AddToCartUseCase(cartRepository),
        removeFromCart = RemoveFromCartUseCase(cartRepository),
    )

    private val productsInArs = ProductSamples.all.map { it.inArs() }

    @Test
    fun `starts loading and then shows the products`() = runTest {
        val viewModel = createViewModel()
        assertEquals(ContentState.Loading, viewModel.state.value.products)

        advanceUntilIdle()

        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)
    }

    @Test
    fun `an empty catalog shows the empty state`() = runTest {
        repository.products = emptyList()

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ContentState.Empty, viewModel.state.value.products)
    }

    @Test
    fun `a failure shows the error and retrying recovers`() = runTest {
        repository.error = AppError.Network
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(ContentState.Error(AppError.Network), viewModel.state.value.products)

        repository.error = null
        viewModel.onIntent(CatalogIntent.RetryClicked)
        assertEquals(ContentState.Loading, viewModel.state.value.products)
        advanceUntilIdle()

        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)
    }

    @Test
    fun `search and category filter the visible products`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(CatalogIntent.CategorySelected(ProductSamples.electronics))
        viewModel.onIntent(CatalogIntent.QueryChanged("monitor"))

        assertEquals(listOf(ProductSamples.monitor.inArs()), viewModel.state.value.visibleProducts)

        viewModel.onIntent(CatalogIntent.ClearFiltersClicked)

        assertEquals(productsInArs, viewModel.state.value.visibleProducts)
    }

    @Test
    fun `the chosen order applies to the filtered products and survives clearing the filters`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(CatalogIntent.SortSelected(ProductSortModel.PRICE_HIGH_TO_LOW))
        viewModel.onIntent(CatalogIntent.CategorySelected(ProductSamples.electronics))
        assertEquals(
            listOf(ProductSamples.monitor, ProductSamples.hardDrive).map { it.inArs() },
            viewModel.state.value.visibleProducts,
        )

        viewModel.onIntent(CatalogIntent.ClearFiltersClicked)
        assertEquals(
            listOf(ProductSamples.monitor, ProductSamples.hardDrive, ProductSamples.ring).map { it.inArs() },
            viewModel.state.value.visibleProducts,
        )
    }

    @Test
    fun `clicking a product opens its detail`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(CatalogIntent.ProductClicked(ProductSamples.ring.id))

            assertEquals(CatalogEffect.OpenProductDetail(ProductSamples.ring.id), awaitItem())
        }
    }

    @Test
    fun `adding and removing update the quantities and the cart counter`() = runTest {
        val ring = ProductSamples.ring
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(0, viewModel.state.value.quantityInCart(ring.id))

        viewModel.onIntent(CatalogIntent.AddToCartClicked(ring.id))
        viewModel.onIntent(CatalogIntent.AddToCartClicked(ring.id))
        viewModel.onIntent(CatalogIntent.AddToCartClicked(ProductSamples.monitor.id))
        advanceUntilIdle()
        assertEquals(2, viewModel.state.value.quantityInCart(ring.id))
        assertEquals(3, viewModel.state.value.cartItemCount)

        viewModel.onIntent(CatalogIntent.RemoveFromCartClicked(ring.id))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.quantityInCart(ring.id))
    }

    @Test
    fun `changes made elsewhere reach the list`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        cartRepository.quantities.value = mapOf(ProductSamples.hardDrive.id to 4)
        advanceUntilIdle()

        assertEquals(4, viewModel.state.value.quantityInCart(ProductSamples.hardDrive.id))
    }

    @Test
    fun `a cart change that cannot be saved shows an error`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        cartRepository.error = AppError.Unknown(IllegalStateException("disk full"))

        viewModel.effects.test {
            viewModel.onIntent(CatalogIntent.AddToCartClicked(ProductSamples.ring.id))

            assertEquals(CatalogEffect.ShowError(cartRepository.error!!), awaitItem())
        }
    }

    @Test
    fun `clicking the cart opens it`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(CatalogIntent.CartClicked)

            assertEquals(CatalogEffect.OpenCart, awaitItem())
        }
    }

    @Test
    fun `a second retry discards the first one, still waiting`() = runTest {
        repository.error = AppError.Network
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Todavía sin conexión: el primer reintento tarda en fallar.
        repository.responseDelay = 10.seconds
        viewModel.onIntent(CatalogIntent.RetryClicked)
        runCurrent()
        // Vuelve la conexión y el usuario reintenta otra vez.
        repository.error = null
        repository.responseDelay = Duration.ZERO
        viewModel.onIntent(CatalogIntent.RetryClicked)
        advanceUntilIdle()

        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)
    }

    @Test
    fun `pulling to refresh downloads the list again and keeps showing it meanwhile`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        val updated = ProductSamples.all.take(1)
        repository.products = updated
        repository.responseDelay = 5.seconds

        viewModel.onIntent(CatalogIntent.RefreshPulled)
        runCurrent()
        assertTrue(viewModel.state.value.isRefreshing)
        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)

        advanceUntilIdle()
        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(ContentState.Content(updated.map { it.inArs() }), viewModel.state.value.products)
    }

    @Test
    fun `a refresh that fails keeps the list and shows the error`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.error = AppError.Network

        viewModel.effects.test {
            viewModel.onIntent(CatalogIntent.RefreshPulled)
            assertEquals(CatalogEffect.ShowError(AppError.Network), awaitItem())
        }
        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)
    }

    @Test
    fun `if the cart cannot be read, the error is shown and the products too`() = runTest {
        cartRepository.error = AppError.Unknown(IllegalStateException("database locked"))
        val viewModel = createViewModel()

        viewModel.effects.test {
            assertEquals(CatalogEffect.ShowError(cartRepository.error!!), awaitItem())
        }
        assertEquals(ContentState.Content(productsInArs), viewModel.state.value.products)
    }
}
