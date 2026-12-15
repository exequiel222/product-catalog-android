package dev.exequiel.catalog.feature.exchangerate.data.mapper

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateEntity
import dev.exequiel.catalog.feature.exchangerate.data.remote.DollarRateDto
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import java.math.BigDecimal

/** Se usa el precio de venta: es lo que paga quien compra en pesos algo que cuesta dólares. */
fun DollarRateDto.toDomain(): ExchangeRateModel = ExchangeRateModel(
    from = CurrencyModel.USD,
    to = CurrencyModel.ARS,
    rate = BigDecimal.valueOf(sellingPrice),
)

fun ExchangeRateEntity.toDomain(): ExchangeRateModel = ExchangeRateModel(
    from = CurrencyModel.valueOf(fromCurrency),
    to = CurrencyModel.valueOf(toCurrency),
    rate = BigDecimal(rate),
)

fun ExchangeRateModel.toEntity(): ExchangeRateEntity = ExchangeRateEntity(
    fromCurrency = from.name,
    toCurrency = to.name,
    rate = rate.toPlainString(),
)
