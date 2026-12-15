package dev.exequiel.catalog.feature.exchangerate.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository

/**
 * Baja la cotización y la guarda. Lo llama la app al arrancar, para que el
 * catálogo la encuentre lista; si falla, queda la última conocida.
 */
class RefreshExchangeRateUseCase(
    private val exchangeRateRepository: ExchangeRateRepository,
) : BaseUseCase<Unit, Unit>() {

    override suspend fun execute(params: Unit) {
        exchangeRateRepository.refreshUsdToArsRate()
    }
}
