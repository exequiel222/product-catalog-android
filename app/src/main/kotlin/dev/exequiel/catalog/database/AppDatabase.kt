package dev.exequiel.catalog.database

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.exequiel.catalog.feature.cart.data.local.CartDao
import dev.exequiel.catalog.feature.cart.data.local.CartItemEntity

/**
 * La base local de la app. Vive fuera de las features, como la navegación, porque
 * es el único lugar que conoce las entidades de todas. Cuando una feature sume una
 * tabla, se registra acá con su DAO.
 */
@Database(entities = [CartItemEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    companion object {
        const val NAME = "catalog.db"
    }
}
