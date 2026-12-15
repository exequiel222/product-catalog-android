package dev.exequiel.catalog.feature.productdetail.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** El último detalle que se bajó de un producto, para mostrarlo sin conexión. */
@Entity(tableName = "product_details")
data class ProductDetailEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    /** En centavos, como `MoneyModel`: un REAL de SQLite redondea. */
    @ColumnInfo(name = "price_cents") val priceCents: Long,
    val currency: String,
    val category: String,
    @ColumnInfo(name = "image_url") val imageUrl: String,
)
