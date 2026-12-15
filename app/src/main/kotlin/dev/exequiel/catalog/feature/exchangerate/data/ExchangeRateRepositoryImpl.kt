package dev.exequiel.catalog.feature.exchangerate.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.feature.exchangerate.data.mapper.toDomain
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Pide la cotización una vez y la guarda en memoria mientras viva la app: así el
 * listado y el detalle muestran los mismos precios. Si la API falla no se guarda
 * nada, y el próximo pedido vuelve a intentar.
 */
class ExchangeRateRepositoryImpl(
    private val api: ExchangeRateApi,
) : ExchangeRateRepository {

    // Si el listado y el detalle la piden a la vez, el segundo espera al primero
    // en lugar de hacer otro pedido.
    private val mutex = Mutex()
    private var cachedUsdToArsRate: ExchangeRateModel? = null

    override suspend fun getUsdToArsRate(): ExchangeRateModel = mutex.withLock {
        cachedUsdToArsRate
            ?: safeCall { api.getOfficialDollar().toDomain() }.also { cachedUsdToArsRate = it }
    }
}
