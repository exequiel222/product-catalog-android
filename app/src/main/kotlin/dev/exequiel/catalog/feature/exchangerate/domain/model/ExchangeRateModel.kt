package dev.exequiel.catalog.feature.exchangerate.domain.model

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import java.math.BigDecimal
import java.math.RoundingMode

/** Cuántas unidades de [to] vale una unidad de [from]. */
data class ExchangeRateModel(
    val from: CurrencyModel,
    val to: CurrencyModel,
    val rate: BigDecimal,
) {
    init {
        require(rate.signum() > 0) { "La cotización tiene que ser positiva: $rate" }
    }

    /** El mismo importe en [to], redondeado al centavo. */
    fun convert(money: MoneyModel): MoneyModel {
        require(money.currency == from) { "Esta cotización convierte $from, no ${money.currency}" }
        val cents = BigDecimal.valueOf(money.cents)
            .multiply(rate)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
        return MoneyModel(cents, to)
    }
}
