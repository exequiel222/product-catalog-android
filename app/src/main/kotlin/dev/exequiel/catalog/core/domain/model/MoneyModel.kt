package dev.exequiel.catalog.core.domain.model

import kotlin.math.roundToLong

/**
 * Un importe en centavos de una [CurrencyModel].
 *
 * Los montos nunca se guardan en `Double`, porque los errores de redondeo se acumulan
 * al sumar y multiplicar. La moneda viaja con el importe: así no se puede mostrar
 * un precio en dólares como si fueran pesos, ni sumar monedas distintas.
 */
data class MoneyModel(val cents: Long, val currency: CurrencyModel) {

    operator fun plus(other: MoneyModel): MoneyModel {
        // require y no AppError: sumar monedas distintas no es algo que el usuario
        // pueda reintentar, es un bug. Tiene que explotar en desarrollo y en los tests.
        require(currency == other.currency) { "No se puede sumar $currency con ${other.currency}" }
        return MoneyModel(cents + other.cents, currency)
    }

    operator fun times(quantity: Int): MoneyModel = MoneyModel(cents * quantity, currency)

    companion object {
        fun zero(currency: CurrencyModel): MoneyModel = MoneyModel(0, currency)

        /** Para montos que llegan con decimales, como los de una API: `109.95` → 10995 centavos. */
        fun of(amount: Double, currency: CurrencyModel): MoneyModel = MoneyModel((amount * 100).roundToLong(), currency)
    }
}
