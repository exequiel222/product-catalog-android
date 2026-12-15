package dev.exequiel.catalog.feature.cart.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CartDao {

    @Query("SELECT * FROM cart_items")
    abstract fun observeAll(): Flow<List<CartItemEntity>>

    /**
     * Suma [delta] a la cantidad (o resta, si es negativo); si queda en cero o
     * menos, borra la fila. Es una transacción: leer y escribir no se mezclan con
     * otro cambio, así dos toques seguidos suman dos.
     */
    @Transaction
    open suspend fun updateQuantity(productId: Int, delta: Int) {
        val quantity = (getQuantity(productId) ?: 0) + delta
        if (quantity > 0) upsert(CartItemEntity(productId, quantity)) else delete(productId)
    }

    @Query("DELETE FROM cart_items WHERE product_id = :productId")
    abstract suspend fun delete(productId: Int)

    @Query("DELETE FROM cart_items")
    abstract suspend fun deleteAll()

    // Protegidos: la cantidad se cambia sólo con updateQuantity, que cuida la regla del cero.
    @Query("SELECT quantity FROM cart_items WHERE product_id = :productId")
    protected abstract suspend fun getQuantity(productId: Int): Int?

    @Upsert
    protected abstract suspend fun upsert(item: CartItemEntity)
}
