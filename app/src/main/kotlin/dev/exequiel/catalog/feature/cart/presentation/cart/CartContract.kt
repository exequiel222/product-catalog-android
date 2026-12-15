package dev.exequiel.catalog.feature.cart.presentation.cart

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.cart.domain.model.CartModel

data class CartState(
    val cart: ContentState<CartModel> = ContentState.Loading,
    /** El diálogo de «¿Vaciar el carrito?» está abierto. */
    val isClearConfirmationVisible: Boolean = false,
) {
    /** «Vaciar» sólo tiene sentido si hay algo que vaciar. */
    val canClear: Boolean get() = cart is ContentState.Content
}

/** Lo que hizo el usuario en el carrito. */
sealed interface CartIntent {
    data class AddClicked(val productId: Int) : CartIntent

    data class RemoveClicked(val productId: Int) : CartIntent

    data class DeleteClicked(val productId: Int) : CartIntent

    data object ClearClicked : CartIntent

    data object ClearConfirmed : CartIntent

    data object ClearDismissed : CartIntent

    data object RetryClicked : CartIntent

    data object BackClicked : CartIntent
}

/** Lo que la pantalla tiene que hacer una sola vez. */
sealed interface CartEffect {
    data object GoBack : CartEffect

    /** Un cambio no se pudo guardar. */
    data class ShowError(val error: AppError) : CartEffect
}
