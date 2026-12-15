package dev.exequiel.catalog.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import dev.exequiel.catalog.feature.cart.data.local.CartDao
import dev.exequiel.catalog.feature.cart.data.local.CartItemEntity
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateDao
import dev.exequiel.catalog.feature.catalog.data.local.ProductDao
import dev.exequiel.catalog.feature.catalog.data.local.ProductEntity
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateEntity
import dev.exequiel.catalog.feature.productdetail.data.local.ProductDetailDao
import dev.exequiel.catalog.feature.productdetail.data.local.ProductDetailEntity

/**
 * La base local de la app. Vive fuera de las features, como la navegación, porque
 * es el único lugar que conoce las entidades de todas. Cuando una feature sume una
 * tabla, se registra acá con su DAO y se sube la versión con su migración: quien
 * ya tiene la app instalada no pierde el carrito.
 *
 * - 1: el carrito.
 * - 2: suma la última cotización conocida (migración automática: sólo agrega una tabla).
 * - 3: suma el último listado y los últimos detalles, para usar la app sin conexión
 *   (migración automática: sólo agrega dos tablas).
 */
@Database(
    entities = [CartItemEntity::class, ExchangeRateEntity::class, ProductEntity::class, ProductDetailEntity::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    abstract fun exchangeRateDao(): ExchangeRateDao

    abstract fun productDao(): ProductDao

    abstract fun productDetailDao(): ProductDetailDao

    companion object {
        const val NAME = "catalog.db"
    }
}
