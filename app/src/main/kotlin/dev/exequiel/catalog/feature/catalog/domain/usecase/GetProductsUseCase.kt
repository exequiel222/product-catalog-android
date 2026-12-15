package dev.exequiel.catalog.feature.catalog.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.repository.ProductRepository
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Los productos del catálogo, con el precio en pesos. */
class GetProductsUseCase(
    private val productRepository: ProductRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
) : BaseUseCase<Unit, List<ProductModel>>() {

    override suspend fun execute(params: Unit): List<ProductModel> = coroutineScope {
        // Se piden en paralelo. Importa la primera vez, cuando todavía no hay
        // cotización guardada y hay que bajar las dos cosas; después la cotización
        // sale de Room al instante. coroutineScope ata los dos pedidos: si uno
        // falla, cancela al otro y relanza el error original, que BaseUseCase
        // convierte en Failure. El refresco de la cotización en segundo plano corre
        // en el scope de la app y no se cancela con el listado.
        val products = async { productRepository.getProducts() }
        val usdToArs = async { exchangeRateRepository.getUsdToArsRate() }
        val rate = usdToArs.await()
        products.await().map { it.convertedWith(rate) }
    }
}
