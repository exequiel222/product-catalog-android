package dev.exequiel.catalog.feature.catalog.presentation.catalog

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.dataOrNull
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductFilterModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductSortModel
import dev.exequiel.catalog.feature.catalog.domain.model.categories

data class CatalogState(
    val products: ContentState<List<ProductModel>> = ContentState.Loading,
    val filter: ProductFilterModel = ProductFilterModel(),
    val sort: ProductSortModel = ProductSortModel.DEFAULT,
    /** Unidades en el carrito por id de producto. */
    val cartQuantities: Map<Int, Int> = emptyMap(),
    /** Se está bajando el listado de nuevo, con el actual a la vista. */
    val isRefreshing: Boolean = false,
) {
    private val loadedProducts: List<ProductModel> get() = products.dataOrNull.orEmpty()

    /** Las categorías para filtrar: las de los productos cargados. */
    val categories: List<CategoryModel> get() = loadedProducts.categories()

    /** Los productos que pasan el filtro, en el orden elegido. */
    val visibleProducts: List<ProductModel> get() = sort.apply(filter.apply(loadedProducts))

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
    data class CategorySelected(val category: CategoryModel?) : CatalogIntent

    data object ClearFiltersClicked : CatalogIntent

    data class SortSelected(val sort: ProductSortModel) : CatalogIntent

    data class ProductClicked(val productId: Int) : CatalogIntent

    data class AddToCartClicked(val productId: Int) : CatalogIntent

    data class RemoveFromCartClicked(val productId: Int) : CatalogIntent

    data object CartClicked : CatalogIntent

    data object MenuClicked : CatalogIntent

    data object RetryClicked : CatalogIntent

    /** Deslizó para actualizar: vuelve a pedir el listado. */
    data object RefreshPulled : CatalogIntent
}

/** Lo que la pantalla tiene que hacer una sola vez. */
sealed interface CatalogEffect {
    data class OpenProductDetail(val productId: Int) : CatalogEffect

    data object OpenCart : CatalogEffect

    data object OpenMenu : CatalogEffect

    /** Un cambio del carrito no se pudo guardar o leer. */
    data class ShowError(val error: AppError) : CatalogEffect
}
