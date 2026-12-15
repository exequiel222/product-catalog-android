package dev.exequiel.catalog.feature.cart.presentation.cart

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.cart.domain.model.CartModel

// Transiciones del CartState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun CartState.loadStarted() = copy(cart = ContentState.Loading)

internal fun CartState.cartChanged(cart: CartModel) =
    copy(cart = if (cart.isEmpty) ContentState.Empty else ContentState.Content(cart))

internal fun CartState.loadFailed(error: AppError) = copy(cart = ContentState.Error(error))

internal fun CartState.clearConfirmationShown() = copy(isClearConfirmationVisible = true)

internal fun CartState.clearConfirmationClosed() = copy(isClearConfirmationVisible = false)
