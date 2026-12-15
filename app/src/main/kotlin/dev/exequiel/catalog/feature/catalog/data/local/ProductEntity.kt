package dev.exequiel.catalog.feature.catalog.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un producto del último listado que se bajó, para mostrarlo sin conexión. */
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    /** El lugar en el listado de la API: así el orden predeterminado se mantiene sin conexión. */
    val position: Int,
    val title: String,
    val description: String,
    /** En centavos, como `MoneyModel`: un REAL de SQLite redondea. */
    @ColumnInfo(name = "price_cents") val priceCents: Long,
    val currency: String,
    val category: String,
    @ColumnInfo(name = "image_url") val imageUrl: String,
)
