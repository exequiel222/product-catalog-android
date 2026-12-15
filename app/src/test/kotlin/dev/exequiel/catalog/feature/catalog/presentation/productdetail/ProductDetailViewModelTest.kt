package dev.exequiel.catalog.feature.catalog.presentation.productdetail

import app.cash.turbine.test
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductUseCase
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
class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    private fun createViewModel(productId: Int) =
        ProductDetailViewModel(productId, GetProductUseCase(repository, FakeExchangeRateRepository()))

    @Test
    fun `loads the product of the route`() = runTest {
        val viewModel = createViewModel(ProductSamples.ring.id)
        advanceUntilIdle()

        assertEquals(ContentState.Content(ProductSamples.ring.inArs()), viewModel.state.value.product)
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
        val viewModel = createViewModel(ProductSamples.monitor.id)
        advanceUntilIdle()

        repository.error = null
        viewModel.onIntent(ProductDetailIntent.RetryClicked)
        advanceUntilIdle()

        assertEquals(ContentState.Content(ProductSamples.monitor.inArs()), viewModel.state.value.product)
    }

    @Test
    fun `back goes back`() = runTest {
        val viewModel = createViewModel(ProductSamples.ring.id)

        viewModel.effects.test {
            viewModel.onIntent(ProductDetailIntent.BackClicked)

            assertEquals(ProductDetailEffect.GoBack, awaitItem())
        }
    }
}
