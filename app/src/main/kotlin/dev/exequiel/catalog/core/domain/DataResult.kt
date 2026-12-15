package dev.exequiel.catalog.core.domain

/** Resultado de un caso de uso: el dato o el motivo por el que no se pudo obtener. */
sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>

    data class Failure(val error: AppError) : DataResult<Nothing>
}

/**
 * El dato, o el error como [AppException]. Sirve para que un caso de uso use otro:
 * adentro de `execute` el error vuelve a viajar como excepción, y la base del caso
 * de uso que lo llamó lo convierte otra vez en [DataResult.Failure].
 */
fun <T> DataResult<T>.getOrThrow(): T = when (this) {
    is DataResult.Success -> data
    is DataResult.Failure -> throw AppException(error)
}
