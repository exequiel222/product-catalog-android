package dev.exequiel.catalog.core.domain

/**
 * Por qué falló una operación, en términos de la app y no de la librería que la ejecutó.
 *
 * La capa de datos traduce cada excepción técnica a uno de estos casos (ver `safeCall`),
 * así el dominio y la UI deciden sin conocer Retrofit, OkHttp ni Room.
 */
sealed interface AppError {
    /** Sin conexión o tiempo de espera agotado: tiene sentido reintentar. */
    data object Network : AppError

    /** Sin sesión, sesión vencida o sin permiso para el recurso. */
    data object Unauthorized : AppError

    data object NotFound : AppError

    data class Server(val code: Int) : AppError

    /** Lo que no se esperaba. Es el único caso que indica un bug. Algo salió mal */
    data class Unknown(val cause: Throwable) : AppError
}

/** Transporta un [AppError] desde la capa de datos hasta el caso de uso. */
class AppException(val error: AppError) : Exception(error.toString())
