package dev.exequiel.catalog.feature.exchangerate.testing

import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateDao
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateEntity

/** La tabla en memoria, con la misma clave que la real: el par de monedas. */
class FakeExchangeRateDao : ExchangeRateDao {

    val rates = mutableMapOf<Pair<String, String>, ExchangeRateEntity>()

    override suspend fun get(from: String, to: String): ExchangeRateEntity? = rates[from to to]

    override suspend fun upsert(rate: ExchangeRateEntity) {
        rates[rate.fromCurrency to rate.toCurrency] = rate
    }
}
