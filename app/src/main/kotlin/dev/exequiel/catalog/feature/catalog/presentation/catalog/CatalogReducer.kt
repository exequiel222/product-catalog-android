package dev.exequiel.catalog.feature.catalog.presentation.catalog

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.toContentState
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductFilterModel

// Transiciones del CatalogState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun CatalogState.loadStarted() = copy(products = ContentState.Loading)

internal fun CatalogState.productsLoaded(products: List<ProductModel>) = copy(products = products.toContentState())

internal fun CatalogState.loadFailed(error: AppError) = copy(products = ContentState.Error(error))

internal fun CatalogState.queryChanged(query: String) = copy(filter = filter.copy(query = query))

internal fun CatalogState.categorySelected(category: CategoryModel?) = copy(filter = filter.copy(category = category))

internal fun CatalogState.filtersCleared() = copy(filter = ProductFilterModel())

internal fun CatalogState.cartQuantitiesChanged(quantities: Map<Int, Int>) = copy(cartQuantities = quantities)
