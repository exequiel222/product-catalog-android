package dev.exequiel.catalog.testing

import kotlinx.coroutines.awaitCancellation

/**
 * Un pedido que no termina nunca, para probar cancelaciones: registra si empezó
 * y si lo cancelaron.
 */
class PendingRequest {
    var started = false
        private set
    var cancelled = false
        private set

    suspend fun <T> await(): T {
        started = true
        try {
            awaitCancellation()
        } finally {
            // awaitCancellation sólo sale por cancelación.
            cancelled = true
        }
    }
}
