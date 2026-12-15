package dev.exequiel.catalog.feature.cart.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una fila por producto en el carrito. Nunca se guarda con cantidad cero. */
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey @ColumnInfo(name = "product_id") val productId: Int,
    val quantity: Int,
)
