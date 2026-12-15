package dev.exequiel.catalog.feature.exchangerate.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

/** La última cotización conocida de un par de monedas. */
@Entity(tableName = "exchange_rates", primaryKeys = ["from_currency", "to_currency"])
data class ExchangeRateEntity(
    @ColumnInfo(name = "from_currency") val fromCurrency: String,
    @ColumnInfo(name = "to_currency") val toCurrency: String,
    /** Como texto: un REAL de SQLite es un Double y no guarda exacto un BigDecimal. */
    val rate: String,
)
