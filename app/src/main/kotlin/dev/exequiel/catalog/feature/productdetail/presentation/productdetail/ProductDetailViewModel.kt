package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartQuantitiesUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.productdetail.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Recibe el id ya resuelto (el módulo de Koin lo saca de la ruta), así el ViewModel
 * no depende de la navegación y se testea sin Android. El carrito lo maneja con los
 * casos de uso de la feature cart, los mismos que usa el listado.
 */
class ProductDetailViewModel(
    private val productId: Int,
    private val getProductDetail: GetProductDetailUseCase,
    private val observeCartQuantities: ObserveCartQuantitiesUseCase,
    private val addToCart: AddToCartUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
) : BaseMviViewModel<ProductDetailState, ProductDetailIntent, ProductDetailEffect>(ProductDetailState()) {

    private var loadJob: Job? = null

    init {
        loadProduct()
        loadCartQuantities()
    }

    override fun onIntent(intent: ProductDetailIntent) {
        when (intent) {
            ProductDetailIntent.BackClicked -> sendEffect(ProductDetailEffect.GoBack)
            ProductDetailIntent.RetryClicked -> loadProduct()
            ProductDetailIntent.AddToCartClicked -> updateCart { addToCart(productId) }
            ProductDetailIntent.RemoveFromCartClicked -> updateCart { removeFromCart(productId) }
            ProductDetailIntent.CartClicked -> sendEffect(ProductDetailEffect.OpenCart)
        }
    }

    private fun loadProduct() {
        loadJob?.cancel()
        setState { loadStarted() }
        loadJob = viewModelScope.launch {
            when (val result = getProductDetail(productId)) {
                is DataResult.Success -> setState { productLoaded(result.data) }
                is DataResult.Failure -> setState { loadFailed(result.error) }
            }
        }
    }

    /** Las cantidades llegan solas con cada cambio, también al volver del carrito. */
    private fun loadCartQuantities() {
        observeCartQuantities()
            .onEach { result ->
                when (result) {
                    is DataResult.Success -> setState { cartQuantitiesChanged(result.data) }
                    is DataResult.Failure -> sendEffect(ProductDetailEffect.ShowError(result.error))
                }
            }
            .launchIn(viewModelScope)
    }

    private fun updateCart(update: suspend () -> DataResult<Unit>) {
        viewModelScope.launch {
            val result = update()
            if (result is DataResult.Failure) sendEffect(ProductDetailEffect.ShowError(result.error))
        }
    }
}
