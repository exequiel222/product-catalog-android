package dev.exequiel.catalog.feature.catalog.presentation.catalog

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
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
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    private fun createViewModel() =
        CatalogViewModel(GetProductsUseCase(repository, FakeExchangeRateRepository()))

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
    fun `clicking a product opens its detail`() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(CatalogIntent.ProductClicked(ProductSamples.ring.id))

            assertEquals(CatalogEffect.OpenProductDetail(ProductSamples.ring.id), awaitItem())
        }
    }
}
