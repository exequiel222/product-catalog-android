package dev.exequiel.catalog.feature.exchangerate.domain.repository

import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel

/** La cotización del dólar. Los métodos tiran [AppException] cuando fallan. */
interface ExchangeRateRepository {
    /** Cuántos pesos hay que pagar por un dólar. */
    suspend fun getUsdToArsRate(): ExchangeRateModel
}
