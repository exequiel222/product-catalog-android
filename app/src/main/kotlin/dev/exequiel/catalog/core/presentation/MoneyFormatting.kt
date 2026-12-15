package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * El importe como se muestra: `$ 1.234,56` en pesos y `US$ 1.234,56` en dólares.
 * Sin centavos no muestra decimales (`$ 55`); con centavos, siempre dos.
 *
 * Los separadores son fijos y no salen del locale del sistema: así el resultado no
 * cambia según la versión de Android ni el idioma del teléfono.
 */
fun MoneyModel.toDisplayText(): String {
    val symbols = DecimalFormatSymbols(Locale.ROOT).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val pattern = if (cents % 100 == 0L) "#,##0" else "#,##0.00"
    val amount = DecimalFormat(pattern, symbols).format(BigDecimal.valueOf(cents, 2))
    return "${currency.symbol} $amount"
}

private val CurrencyModel.symbol: String
    get() = when (this) {
        CurrencyModel.ARS -> "$"
        CurrencyModel.USD -> "US$"
    }
