package dev.exequiel.catalog.core.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException

/**
 * La estrategia offline de toda la app, la única: primero la red y, si no se
 * puede, lo último que se bajó.
 *
 * - Con conexión, baja el dato con [fetch], lo guarda con [save] y lo devuelve:
 *   la pantalla siempre ve lo del momento.
 * - Si la API no responde (sin conexión o con el servidor caído), devuelve lo
 *   último guardado con [loadLastKnown]. Si nunca se guardó nada, el error sigue
 *   viaje y la pantalla muestra el error con su reintento.
 * - Si la API responde que no existe o que no hay permiso, eso no se tapa con un
 *   dato viejo: el error sigue viaje.
 *
 * Cada repositorio que guarda algo localmente la usa con su DAO; ver
 * `ProductRepositoryImpl`, `ProductDetailRepositoryImpl` y
 * `ExchangeRateRepositoryImpl`.
 */
suspend fun <T : Any> fetchWithLastKnown(
    fetch: suspend () -> T,
    save: suspend (T) -> Unit,
    loadLastKnown: suspend () -> T?,
): T {
    val fresh = try {
        safeCall { fetch() }
    } catch (e: AppException) {
        if (!e.error.allowsLastKnown()) throw e
        return safeCall { loadLastKnown() } ?: throw e
    }
    safeCall { save(fresh) }
    return fresh
}

private fun AppError.allowsLastKnown(): Boolean = this is AppError.Network || this is AppError.Server
