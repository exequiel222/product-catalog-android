package dev.exequiel.catalog.feature.catalog.presentation.catalog

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.dataOrNull
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.domain.model.ProductFilter
import dev.exequiel.catalog.feature.catalog.domain.model.categories

data class CatalogState(
    val products: ContentState<List<Product>> = ContentState.Loading,
    val filter: ProductFilter = ProductFilter(),
    /** Unidades en el carrito por id de producto. */
    val cartQuantities: Map<Int, Int> = emptyMap(),
) {
    private val loadedProducts: List<Product> get() = products.dataOrNull.orEmpty()

    /** Las categorías para filtrar: las de los productos cargados. */
    val categories: List<Category> get() = loadedProducts.categories()

    /** Los productos que pasan el filtro. */
    val visibleProducts: List<Product> get() = filter.apply(loadedProducts)

    /** Hay productos, pero ninguno coincide con el filtro. */
    val hasNoResults: Boolean get() = loadedProducts.isNotEmpty() && visibleProducts.isEmpty()

    /** Unidades en el carrito, para el contador del ícono. */
    val cartItemCount: Int get() = cartQuantities.values.sum()

    fun quantityInCart(productId: Int): Int = cartQuantities[productId] ?: 0
}

/** Lo que hizo el usuario en el catálogo. */
sealed interface CatalogIntent {
    data class QueryChanged(val query: String) : CatalogIntent

    /** `null` es «Todas». */
    data class CategorySelected(val category: Category?) : CatalogIntent

    data object ClearFiltersClicked : CatalogIntent

    data class ProductClicked(val productId: Int) : CatalogIntent

    data class AddToCartClicked(val productId: Int) : CatalogIntent

    data class RemoveFromCartClicked(val productId: Int) : CatalogIntent

    data object CartClicked : CatalogIntent

    data object RetryClicked : CatalogIntent
}

/** Lo que la pantalla tiene que hacer una sola vez. */
sealed interface CatalogEffect {
    data class OpenProductDetail(val productId: Int) : CatalogEffect

    data object OpenCart : CatalogEffect

    /** Un cambio del carrito no se pudo guardar o leer. */
    data class ShowError(val error: AppError) : CatalogEffect
}
