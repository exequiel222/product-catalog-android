package dev.exequiel.catalog.feature.exchangerate.data

import dev.exequiel.catalog.core.data.fetchWithLastKnown
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateDao
import dev.exequiel.catalog.feature.exchangerate.data.mapper.toDomain
import dev.exequiel.catalog.feature.exchangerate.data.mapper.toEntity
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository

/**
 * La cotización, siempre recién bajada de la API y guardada en Room. Si la API no
 * responde, vale la última conocida, con la estrategia de toda la app
 * ([fetchWithLastKnown]): una caída de la API no corta el catálogo.
 */
class ExchangeRateRepositoryImpl(
    private val api: ExchangeRateApi,
    private val dao: ExchangeRateDao,
) : ExchangeRateRepository {

    override suspend fun getUsdToArsRate(): ExchangeRateModel = fetchWithLastKnown(
        fetch = { api.getOfficialDollar().toDomain() },
        save = { rate -> dao.upsert(rate.toEntity()) },
        loadLastKnown = { dao.get(from = CurrencyModel.USD.name, to = CurrencyModel.ARS.name)?.toDomain() },
    )
}
