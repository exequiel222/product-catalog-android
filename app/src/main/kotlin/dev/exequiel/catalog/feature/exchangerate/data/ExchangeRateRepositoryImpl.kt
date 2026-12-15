package dev.exequiel.catalog.feature.exchangerate.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateDao
import dev.exequiel.catalog.feature.exchangerate.data.mapper.toDomain
import dev.exequiel.catalog.feature.exchangerate.data.mapper.toEntity
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import dev.exequiel.catalog.feature.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * La cotización con su último valor conocido guardado en Room:
 *
 * - Si hay una guardada, se devuelve al instante, sin esperar a la red. Si no se
 *   bajó en los últimos [MAX_AGE], se pide otra en segundo plano y queda para la
 *   próxima. Si ese pedido falla, sigue valiendo la guardada: una caída de la API
 *   no corta el catálogo.
 * - Si no hay ninguna (la primera vez que se abre la app), hay que esperar a la
 *   API, y si falla, falla.
 *
 * La app la baja apenas arranca, así lo normal es que el catálogo ya la encuentre
 * fresca. El pedido en segundo plano corre en [appScope] y no en el del que la
 * pidió: si el usuario cierra la pantalla, la cotización igual se guarda.
 */
class ExchangeRateRepositoryImpl(
    private val api: ExchangeRateApi,
    private val dao: ExchangeRateDao,
    private val appScope: CoroutineScope,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ExchangeRateRepository {

    // Si se pide desde varios lugares a la vez, uno baja y los demás esperan y
    // usan lo que bajó, en lugar de hacer otro pedido.
    private val mutex = Mutex()

    /** Cuándo se bajó por última vez en esta sesión; null si todavía no se bajó. */
    private var lastDownload: TimeMark? = null

    override suspend fun getUsdToArsRate(): ExchangeRateModel {
        val saved = loadSaved() ?: return refreshUsdToArsRate()
        if (isStale()) refreshInBackground()
        return saved
    }

    override suspend fun refreshUsdToArsRate(): ExchangeRateModel = mutex.withLock {
        if (!isStale()) loadSaved()?.let { return@withLock it }
        val rate = safeCall { api.getOfficialDollar().toDomain() }
        dao.upsert(rate.toEntity())
        lastDownload = timeSource.markNow()
        rate
    }

    private fun refreshInBackground() {
        appScope.launch {
            try {
                refreshUsdToArsRate()
            } catch (e: AppException) {
                // Sin red o con la API caída queda la última conocida; se reintenta
                // la próxima vez que se pida. Un error que no es AppException es un
                // bug y no se tapa.
            }
        }
    }

    private fun isStale(): Boolean = lastDownload?.let { it.elapsedNow() >= MAX_AGE } ?: true

    private suspend fun loadSaved(): ExchangeRateModel? =
        dao.get(from = CurrencyModel.USD.name, to = CurrencyModel.ARS.name)?.toDomain()

    companion object {
        /** El oficial cambia pocas veces por día: más seguido que esto no hace falta pedirlo. */
        val MAX_AGE = 15.minutes
    }
}
