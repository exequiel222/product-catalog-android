package dev.exequiel.catalog.feature.catalog.presentation.productdetail

import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel

data class ProductDetailState(
    val product: ContentState<ProductModel> = ContentState.Loading,
)

/** Lo que hizo el usuario en el detalle. */
sealed interface ProductDetailIntent {
    data object BackClicked : ProductDetailIntent

    data object RetryClicked : ProductDetailIntent
}

/** Lo que la pantalla tiene que hacer una sola vez. */
sealed interface ProductDetailEffect {
    data object GoBack : ProductDetailEffect
}
