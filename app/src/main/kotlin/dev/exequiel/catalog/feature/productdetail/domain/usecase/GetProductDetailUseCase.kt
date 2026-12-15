package dev.exequiel.catalog.feature.productdetail.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.domain.repository.ProductDetailRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** El detalle de un producto por su id, con el precio en pesos. */
class GetProductDetailUseCase(
    private val productDetailRepository: ProductDetailRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
) : BaseUseCase<Int, ProductDetailModel>() {

    override suspend fun execute(params: Int): ProductDetailModel = coroutineScope {
        // Se piden en paralelo. Importa la primera vez, cuando todavía no hay
        // cotización guardada y hay que bajar las dos cosas; después la cotización
        // sale de Room al instante. coroutineScope ata los dos pedidos: si uno
        // falla, cancela al otro y relanza el error original, que BaseUseCase
        // convierte en Failure. El refresco de la cotización en segundo plano corre
        // en el scope de la app y no se cancela con el detalle.
        val product = async { productDetailRepository.getProductDetail(params) }
        val usdToArs = async { exchangeRateRepository.getUsdToArsRate() }
        val rate = usdToArs.await()
        product.await().convertedWith(rate)
    }
}
