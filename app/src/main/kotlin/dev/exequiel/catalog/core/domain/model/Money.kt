package dev.exequiel.catalog.core.domain.model

import kotlin.math.roundToLong

/**
 * Un importe en centavos. Los montos nunca se guardan en `Double`: los errores de
 * redondeo se acumulan al sumar y multiplicar.
 */
@JvmInline
value class Money(val cents: Long) {

    operator fun plus(other: Money): Money = Money(cents + other.cents)

    operator fun times(quantity: Int): Money = Money(cents * quantity)

    companion object {
        val ZERO = Money(0)

        /** Para montos que llegan con decimales, como los de una API: `109.95` → 10995 centavos. */
        fun of(amount: Double): Money = Money((amount * 100).roundToLong())
    }
}
