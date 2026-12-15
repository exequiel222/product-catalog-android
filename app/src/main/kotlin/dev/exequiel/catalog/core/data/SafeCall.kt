package dev.exequiel.catalog.core.data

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
        throw e
    } catch (e: AppException) {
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
