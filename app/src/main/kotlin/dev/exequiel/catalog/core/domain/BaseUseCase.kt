package dev.exequiel.catalog.core.domain

import kotlinx.coroutines.CancellationException

/**
 * Una operación del dominio que se ejecuta una vez.
 *
 * Las subclases implementan [execute] y pueden tirar [AppException]; quien la usa
 * siempre recibe un [DataResult], nunca una excepción. La cancelación se relanza
 * para no romper la concurrencia estructurada.
 */
abstract class BaseUseCase<in P, out R> {

    protected abstract suspend fun execute(params: P): R

    suspend operator fun invoke(params: P): DataResult<R> =
        try {
            DataResult.Success(execute(params))
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            DataResult.Failure(e.error)
        } catch (e: Throwable) {
            // Punto único para reportar errores inesperados a un servicio de crashes.
            DataResult.Failure(AppError.Unknown(e))
        }
}

/** Permite llamar `getProducts()` en lugar de `getProducts(Unit)`. */
suspend operator fun <R> BaseUseCase<Unit, R>.invoke(): DataResult<R> = invoke(Unit)
