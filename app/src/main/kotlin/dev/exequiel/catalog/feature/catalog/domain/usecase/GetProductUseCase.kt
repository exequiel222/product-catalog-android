package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Un producto por su id, con el precio en pesos. */
class GetProductUseCase(
    private val productRepository: ProductRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
) : BaseUseCase<Int, ProductModel>() {

    override suspend fun execute(params: Int): ProductModel = coroutineScope {
        // Se piden en paralelo; si uno falla, se cancela el otro.
        val product = async { productRepository.getProduct(params) }
        val usdToArs = async { exchangeRateRepository.getUsdToArsRate() }
        val rate = usdToArs.await()
        product.await().convertedWith(rate)
    }
}
