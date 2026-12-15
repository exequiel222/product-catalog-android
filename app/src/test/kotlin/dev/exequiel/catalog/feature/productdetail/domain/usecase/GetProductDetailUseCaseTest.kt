package dev.exequiel.catalog.feature.productdetail.domain.usecase

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateRepository
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository
import dev.exequiel.catalog.feature.productdetail.testing.FakeProductDetailRepository
import dev.exequiel.catalog.feature.productdetail.testing.ProductDetailSamples
import dev.exequiel.catalog.testing.PendingRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun `if the rate fails while the product is on its way, that request is cancelled`() = runTest {
        val productRequest = PendingRequest()
        val pendingProduct = object : ProductDetailRepository {
            override suspend fun getProductDetail(productId: Int): ProductDetailModel = productRequest.await()
        }
        exchangeRateRepository.error = AppError.Network

        val result = GetProductDetailUseCase(pendingProduct, exchangeRateRepository)(ProductDetailSamples.ring.id)

        assertEquals(DataResult.Failure(AppError.Network), result)
        assertTrue(productRequest.started)
        assertTrue(productRequest.cancelled)
    }
}
