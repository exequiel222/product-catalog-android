package dev.exequiel.catalog.feature.exchangerate.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRate
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import java.math.BigDecimal

/** Cotización fija. Con [error] distinto de null, cada pedido falla con ese error. */
class FakeExchangeRateRepository(
    var rate: ExchangeRate = USD_TO_ARS,
    var error: AppError? = null,
) : ExchangeRateRepository {

    override suspend fun getUsdToArsRate(): ExchangeRate {
        error?.let { throw AppException(it) }
        return rate
    }

    companion object {
        /** Un número redondo para que los precios esperados se lean fácil en los tests. */
        val USD_TO_ARS = ExchangeRate(from = Currency.USD, to = Currency.ARS, rate = BigDecimal("1000"))
    }
}
