package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.testing.FakeProductRepository
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
                Money(99_900_000, Currency.ARS),
                Money(1_099_000, Currency.ARS),
                Money(6_400_000, Currency.ARS),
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
    fun `the detail also comes in pesos`() = runTest {
        val getProduct = GetProductUseCase(productRepository, exchangeRateRepository)

        val product = (getProduct(ProductSamples.ring.id) as DataResult.Success).data

        assertEquals(Money(1_099_000, Currency.ARS), product.price)
    }
}
