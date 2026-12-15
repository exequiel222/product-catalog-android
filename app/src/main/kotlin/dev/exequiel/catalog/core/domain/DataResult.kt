package dev.exequiel.catalog.core.domain

/** Resultado de un caso de uso: el dato o el motivo por el que no se pudo obtener. */
sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>

    data class Failure(val error: AppError) : DataResult<Nothing>
}
