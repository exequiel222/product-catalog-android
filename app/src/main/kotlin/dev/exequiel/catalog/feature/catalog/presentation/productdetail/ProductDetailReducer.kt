package dev.exequiel.catalog.feature.catalog.presentation.productdetail

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.catalog.domain.model.Product

// Transiciones del ProductDetailState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun ProductDetailState.loadStarted() = copy(product = ContentState.Loading)

internal fun ProductDetailState.productLoaded(product: Product) = copy(product = ContentState.Content(product))

internal fun ProductDetailState.loadFailed(error: AppError) = copy(product = ContentState.Error(error))
