package dev.exequiel.catalog.feature.exchangerate.domain.repository

import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel

/** La cotización del dólar. Los métodos tiran [AppException] cuando fallan. */
interface ExchangeRateRepository {
    /**
     * Cuántos pesos hay que pagar por un dólar. Devuelve la última cotización
     * conocida aunque la API esté caída; falla sólo si nunca se pudo bajar una.
     */
    suspend fun getUsdToArsRate(): ExchangeRateModel

    /** Baja la cotización y la guarda, salvo que ya sea reciente. */
    suspend fun refreshUsdToArsRate(): ExchangeRateModel
}
