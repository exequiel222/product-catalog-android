package dev.exequiel.catalog.feature.exchangerate.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ExchangeRateDao {
    @Query("SELECT * FROM exchange_rates WHERE from_currency = :from AND to_currency = :to")
    suspend fun get(from: String, to: String): ExchangeRateEntity?

    /** Guarda la cotización; si ya había una del mismo par, la reemplaza. */
    @Upsert
    suspend fun upsert(rate: ExchangeRateEntity)
}
