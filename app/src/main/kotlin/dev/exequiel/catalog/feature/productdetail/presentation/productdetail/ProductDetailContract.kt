package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.dataOrNull
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel

data class ProductDetailState(
    val product: ContentState<ProductDetailModel> = ContentState.Loading,
    /** Unidades en el carrito por id de producto. */
    val cartQuantities: Map<Int, Int> = emptyMap(),
) {
    /** Unidades de este producto en el carrito; 0 mientras no cargó. */
    val quantityInCart: Int get() = product.dataOrNull?.let { cartQuantities[it.id] } ?: 0

    /** Unidades en el carrito, para el contador del ícono. */
    val cartItemCount: Int get() = cartQuantities.values.sum()
}

/** Lo que hizo el usuario en el detalle. */
sealed interface ProductDetailIntent {
    data object BackClicked : ProductDetailIntent

    data object RetryClicked : ProductDetailIntent

    data object AddToCartClicked : ProductDetailIntent

    data object RemoveFromCartClicked : ProductDetailIntent

    data object CartClicked : ProductDetailIntent
}

/** Lo que la pantalla tiene que hacer una sola vez. */
sealed interface ProductDetailEffect {
    data object GoBack : ProductDetailEffect

    data object OpenCart : ProductDetailEffect

    /** Un cambio del carrito no se pudo guardar o leer. */
    data class ShowError(val error: AppError) : ProductDetailEffect
}
