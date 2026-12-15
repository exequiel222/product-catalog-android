package dev.exequiel.catalog.feature.exchangerate.domain.model

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import java.math.BigDecimal
import java.math.RoundingMode

/** Cuántas unidades de [to] vale una unidad de [from]. */
data class ExchangeRate(
    val from: Currency,
    val to: Currency,
    val rate: BigDecimal,
) {
    init {
        require(rate.signum() > 0) { "La cotización tiene que ser positiva: $rate" }
    }

    /** El mismo importe en [to], redondeado al centavo. */
    fun convert(money: Money): Money {
        require(money.currency == from) { "Esta cotización convierte $from, no ${money.currency}" }
        val cents = BigDecimal.valueOf(money.cents)
            .multiply(rate)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
        return Money(cents, to)
    }
}
