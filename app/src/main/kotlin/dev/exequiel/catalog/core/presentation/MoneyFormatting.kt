package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.model.Money
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * El importe en pesos argentinos: `$ 1.234,56`, o `$ 55` si no tiene centavos.
 *
 * Los separadores son fijos y no salen del locale del sistema: así el resultado no
 * cambia según la versión de Android ni el idioma del teléfono.
 */
fun Money.toArsText(): String {
    val symbols = DecimalFormatSymbols(Locale.ROOT).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val pattern = if (cents % 100 == 0L) "#,##0" else "#,##0.00"
    return "$ " + DecimalFormat(pattern, symbols).format(BigDecimal.valueOf(cents, 2))
}
