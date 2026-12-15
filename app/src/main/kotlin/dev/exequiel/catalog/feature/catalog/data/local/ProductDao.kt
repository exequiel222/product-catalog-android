package dev.exequiel.catalog.feature.catalog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY position")
    suspend fun getAll(): List<ProductEntity>

    /**
     * Guarda el listado nuevo en lugar del anterior, todo junto: un producto que
     * la API ya no trae deja de aparecer, y nunca se ve medio listado viejo.
     */
    @Transaction
    suspend fun replaceAll(products: List<ProductEntity>) {
        deleteAll()
        insertAll(products)
    }

    @Query("DELETE FROM products")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(products: List<ProductEntity>)
}
