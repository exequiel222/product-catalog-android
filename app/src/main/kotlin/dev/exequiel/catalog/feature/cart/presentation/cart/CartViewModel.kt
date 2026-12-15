package dev.exequiel.catalog.feature.cart.presentation.cart

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ClearCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.DeleteCartItemUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CartViewModel(
    private val observeCart: ObserveCartUseCase,
    private val addToCart: AddToCartUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val deleteCartItem: DeleteCartItemUseCase,
    private val clearCart: ClearCartUseCase,
) : BaseMviViewModel<CartState, CartIntent, CartEffect>(CartState()) {

    private var loadJob: Job? = null

    init {
        loadCart()
    }

    override fun onIntent(intent: CartIntent) {
        when (intent) {
            is CartIntent.AddClicked -> updateCart { addToCart(intent.productId) }
            is CartIntent.RemoveClicked -> updateCart { removeFromCart(intent.productId) }
            is CartIntent.DeleteClicked -> updateCart { deleteCartItem(intent.productId) }
            CartIntent.ClearClicked -> setState { clearConfirmationShown() }
            CartIntent.ClearConfirmed -> {
                setState { clearConfirmationClosed() }
                updateCart { clearCart() }
            }
            CartIntent.ClearDismissed -> setState { clearConfirmationClosed() }
            CartIntent.RetryClicked -> loadCart()
            CartIntent.BackClicked -> sendEffect(CartEffect.GoBack)
        }
    }

    /** Escucha el carrito: cada cambio guardado vuelve por acá, no hace falta actualizar el estado a mano. */
    private fun loadCart() {
        loadJob?.cancel()
        setState { loadStarted() }
        loadJob = observeCart()
            .onEach { result ->
                when (result) {
                    is DataResult.Success -> setState { cartChanged(result.data) }
                    is DataResult.Failure -> setState { loadFailed(result.error) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun updateCart(update: suspend () -> DataResult<Unit>) {
        viewModelScope.launch {
            val result = update()
            if (result is DataResult.Failure) sendEffect(CartEffect.ShowError(result.error))
        }
    }
}
