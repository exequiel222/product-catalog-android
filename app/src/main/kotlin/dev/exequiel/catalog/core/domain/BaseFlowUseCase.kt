package dev.exequiel.catalog.core.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Una operación del dominio que se observa: emite cada vez que el dato cambia
 * (por ejemplo, una tabla de Room).
 *
 * Un error termina el flujo con un [DataResult.Failure]; para reintentar se vuelve
 * a invocar el caso de uso.
 */
abstract class BaseFlowUseCase<in P, out R> {

    protected abstract fun execute(params: P): Flow<R>

    operator fun invoke(params: P): Flow<DataResult<R>> =
        // execute corre adentro del flujo para que el catch cubra también lo que
        // lance al armarlo (una validación de params, por ejemplo), no sólo lo
        // que lance al emitir.
        flow { emitAll(execute(params)) }
            .map<R, DataResult<R>> {
                DataResult.Success(data = it)
            }
            .catch {
                e -> emit(
                        value = DataResult.Failure(
                                // Errores inesperados a un servicio de crashes.
                                error = (e as? AppException)?.error ?: AppError.Unknown(e)
                            )
                        )
            }
}

/** Permite llamar `observeCart()` en lugar de `observeCart(Unit)`. */
operator fun <R> BaseFlowUseCase<Unit, R>.invoke(): Flow<DataResult<R>> = invoke(Unit)
