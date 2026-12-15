package dev.exequiel.catalog.feature.catalog.domain.model

/**
 * El orden del catálogo. Va aparte del filtro: ordenar no saca productos, así que
 * «Limpiar filtros» no lo cambia. [DEFAULT] es el orden en que llegan de la API.
 */
enum class ProductSortModel {
    DEFAULT,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    NAME_A_TO_Z,
    NAME_Z_TO_A,
    ;

    // Los precios se comparan en centavos: a esta altura están todos en pesos.
    // Los nombres, sin distinguir mayúsculas. El orden es estable: dos productos
    // con el mismo precio quedan como venían.
    fun apply(products: List<ProductModel>): List<ProductModel> = when (this) {
        DEFAULT -> products
        PRICE_LOW_TO_HIGH -> products.sortedBy { it.price.cents }
        PRICE_HIGH_TO_LOW -> products.sortedByDescending { it.price.cents }
        NAME_A_TO_Z -> products.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
        NAME_Z_TO_A -> products.sortedWith(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title })
    }
}
