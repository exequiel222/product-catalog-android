package dev.exequiel.catalog.feature.exchangerate.data.mapper

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.feature.exchangerate.data.remote.DollarRateDto
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRate
import java.math.BigDecimal

/** Se usa el precio de venta: es lo que paga quien compra en pesos algo que cuesta dólares. */
fun DollarRateDto.toDomain(): ExchangeRate = ExchangeRate(
    from = Currency.USD,
    to = Currency.ARS,
    rate = BigDecimal.valueOf(sellingPrice),
)
