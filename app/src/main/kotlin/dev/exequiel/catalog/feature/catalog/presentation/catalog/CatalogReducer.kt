package dev.exequiel.catalog.feature.catalog.presentation.catalog

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.toContentState
import dev.exequiel.catalog.feature.catalog.domain.model.Category
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.domain.model.ProductFilter

// Transiciones del CatalogState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun CatalogState.loadStarted() = copy(products = ContentState.Loading)

internal fun CatalogState.productsLoaded(products: List<Product>) = copy(products = products.toContentState())

internal fun CatalogState.loadFailed(error: AppError) = copy(products = ContentState.Error(error))

internal fun CatalogState.queryChanged(query: String) = copy(filter = filter.copy(query = query))

internal fun CatalogState.categorySelected(category: Category?) = copy(filter = filter.copy(category = category))

internal fun CatalogState.filtersCleared() = copy(filter = ProductFilter())

internal fun CatalogState.cartQuantitiesChanged(quantities: Map<Int, Int>) = copy(cartQuantities = quantities)
