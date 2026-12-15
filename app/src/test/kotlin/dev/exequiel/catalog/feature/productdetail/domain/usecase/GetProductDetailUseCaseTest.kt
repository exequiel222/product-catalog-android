package dev.exequiel.catalog.feature.productdetail.domain.usecase

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.feature.productdetail.testing.FakeProductDetailRepository
import dev.exequiel.catalog.feature.productdetail.testing.ProductDetailSamples
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetProductDetailUseCaseTest {

    private val productDetailRepository = FakeProductDetailRepository()
    private val exchangeRateRepository = FakeExchangeRateRepository()
    private val getProductDetail = GetProductDetailUseCase(productDetailRepository, exchangeRateRepository)

    @Test
    fun `the price comes in pesos`() = runTest {
        val product = (getProductDetail(ProductDetailSamples.ring.id) as DataResult.Success).data

        assertEquals(MoneyModel(1_099_000, CurrencyModel.ARS), product.price)
    }

    @Test
    fun `without the exchange rate the detail cannot be shown`() = runTest {
        exchangeRateRepository.error = AppError.Network

        assertEquals(DataResult.Failure(AppError.Network), getProductDetail(ProductDetailSamples.ring.id))
    }

    @Test
    fun `an unknown product is reported as not found`() = runTest {
        assertEquals(DataResult.Failure(AppError.NotFound), getProductDetail(999))
    }
}
