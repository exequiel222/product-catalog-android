package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import dev.exequiel.catalog.feature.catalog.testing.FakeProductRepository
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.testing.PendingRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetProductsUseCaseTest {

    private val productRepository = FakeProductRepository()
    private val exchangeRateRepository = FakeExchangeRateRepository()
    private val getProducts = GetProductsUseCase(productRepository, exchangeRateRepository)

    @Test
    fun `prices come in pesos`() = runTest {
        val result = getProducts()

        val prices = (result as DataResult.Success).data.map { it.price }
        assertEquals(
            listOf(
                MoneyModel(99_900_000, CurrencyModel.ARS),
                MoneyModel(1_099_000, CurrencyModel.ARS),
                MoneyModel(6_400_000, CurrencyModel.ARS),
            ),
            prices,
        )
    }

    @Test
    fun `without the exchange rate the products cannot be shown`() = runTest {
        exchangeRateRepository.error = AppError.Network

        assertEquals(DataResult.Failure(AppError.Network), getProducts())
    }

    @Test
    fun `a failure of the products is reported`() = runTest {
        productRepository.error = AppError.Server(500)

        assertEquals(DataResult.Failure(AppError.Server(500)), getProducts())
    }

    @Test
    fun `if the rate fails while the products are on their way, that request is cancelled`() = runTest {
        // La primera vez, sin conexión y sin cotización guardada.
        val productsRequest = PendingRequest()
        val pendingProducts = object : ProductRepository {
            override suspend fun getProducts(): List<ProductModel> = productsRequest.await()
        }
        exchangeRateRepository.error = AppError.Network

        val result = GetProductsUseCase(pendingProducts, exchangeRateRepository)()

        assertEquals(DataResult.Failure(AppError.Network), result)
        assertTrue(productsRequest.started)
        assertTrue(productsRequest.cancelled)
    }
}
