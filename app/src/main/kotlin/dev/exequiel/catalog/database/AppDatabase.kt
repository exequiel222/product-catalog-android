package dev.exequiel.catalog.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import dev.exequiel.catalog.feature.cart.data.local.CartDao
import dev.exequiel.catalog.feature.cart.data.local.CartItemEntity
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateDao
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateEntity

/**
 * La base local de la app. Vive fuera de las features, como la navegación, porque
 * es el único lugar que conoce las entidades de todas. Cuando una feature sume una
 * tabla, se registra acá con su DAO y se sube la versión con su migración: quien
 * ya tiene la app instalada no pierde el carrito.
 *
 * - 1: el carrito.
 * - 2: suma la última cotización conocida (migración automática: sólo agrega una tabla).
 */
@Database(
    entities = [CartItemEntity::class, ExchangeRateEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    abstract fun exchangeRateDao(): ExchangeRateDao

    companion object {
        const val NAME = "catalog.db"
    }
}
