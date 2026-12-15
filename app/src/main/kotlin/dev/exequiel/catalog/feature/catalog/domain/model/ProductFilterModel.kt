package dev.exequiel.catalog.feature.catalog.domain.model

/**
 * El filtro del catálogo: texto libre sobre el título y, opcionalmente, una categoría.
 * Sin texto ni categoría deja pasar todo.
 */
data class ProductFilterModel(
    val query: String = "",
    val category: CategoryModel? = null,
) {
    val isActive: Boolean get() = query.isNotBlank() || category != null

    fun matches(product: ProductModel): Boolean =
        (category == null || product.category == category) &&
            (query.isBlank() || product.title.contains(query.trim(), ignoreCase = true))

    fun apply(products: List<ProductModel>): List<ProductModel> = products.filter(::matches)
}
