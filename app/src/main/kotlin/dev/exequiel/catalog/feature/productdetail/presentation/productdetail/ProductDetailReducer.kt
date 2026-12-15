package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

// Transiciones del ProductDetailState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun ProductDetailState.loadStarted() = copy(product = ContentState.Loading)

internal fun ProductDetailState.productLoaded(product: ProductDetailModel) = copy(product = ContentState.Content(product))

internal fun ProductDetailState.loadFailed(error: AppError) = copy(product = ContentState.Error(error))
