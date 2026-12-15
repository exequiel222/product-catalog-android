package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

data class ProductDetailState(
    val product: ContentState<ProductDetailModel> = ContentState.Loading,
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
