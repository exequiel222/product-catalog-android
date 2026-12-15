package dev.exequiel.catalog.core.data.network

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Ejecuta un acceso a datos y traduce cualquier excepción técnica a un [AppError].
 *
 * Es el único lugar que conoce las excepciones de las librerías: si cambia el
 * cliente de red, cambia sólo [toAppError].
 */
suspend fun <T> safeCall(block: suspend () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        // La cancelación no es un error: es cómo las corrutinas avisan que hay que
        // cortar (se cerró la pantalla, se reemplazó la carga, falló una tarea
        // hermana). Si la tradujéramos, se mostraría como un error y la corrutina
        // seguiría viva en lugar de terminar.
        throw e
    } catch (e: AppException) {
        // Ya viene traducida (un safeCall anidado o un error lanzado a propósito):
        // envolverla otra vez la convertiría en Unknown y perdería el error real.
        throw e
    } catch (e: Throwable) {
        throw AppException(e.toAppError())
    }

private fun Throwable.toAppError(): AppError = when (this) {
    is IOException -> AppError.Network
    is HttpException -> when (code()) {
        401, 403 -> AppError.Unauthorized
        404 -> AppError.NotFound
        else -> AppError.Server(code())
    }
    else -> AppError.Unknown(this)
}
