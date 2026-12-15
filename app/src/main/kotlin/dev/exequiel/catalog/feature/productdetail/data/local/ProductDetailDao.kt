package dev.exequiel.catalog.feature.productdetail.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ProductDetailDao {
    @Query("SELECT * FROM product_details WHERE id = :productId")
    suspend fun get(productId: Int): ProductDetailEntity?

    /** Guarda el detalle; si ya había uno del mismo producto, lo reemplaza. */
    @Upsert
    suspend fun upsert(productDetail: ProductDetailEntity)
}
