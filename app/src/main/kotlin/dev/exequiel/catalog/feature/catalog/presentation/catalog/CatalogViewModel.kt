package dev.exequiel.catalog.feature.catalog.presentation.catalog

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.cart.domain.usecase.AddToCartUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.ObserveCartQuantitiesUseCase
import dev.exequiel.catalog.feature.cart.domain.usecase.RemoveFromCartUseCase
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val getProducts: GetProductsUseCase,
    private val observeCartQuantities: ObserveCartQuantitiesUseCase,
    private val addToCart: AddToCartUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
) : BaseMviViewModel<CatalogState, CatalogIntent, CatalogEffect>(CatalogState()) {

    private var loadJob: Job? = null

    init {
        // La carga inicial vive acá: corre una vez y sobrevive a la rotación.
        loadProducts()
        loadCartQuantities()
    }

    override fun onIntent(intent: CatalogIntent) {
        when (intent) {
            is CatalogIntent.QueryChanged -> setState { queryChanged(intent.query) }
            is CatalogIntent.CategorySelected -> setState { categorySelected(intent.category) }
            CatalogIntent.ClearFiltersClicked -> setState { filtersCleared() }
            is CatalogIntent.SortSelected -> setState { sortSelected(intent.sort) }
            is CatalogIntent.ProductClicked -> sendEffect(CatalogEffect.OpenProductDetail(intent.productId))
            is CatalogIntent.AddToCartClicked -> updateCart { addToCart(intent.productId) }
            is CatalogIntent.RemoveFromCartClicked -> updateCart { removeFromCart(intent.productId) }
            CatalogIntent.CartClicked -> sendEffect(CatalogEffect.OpenCart)
            CatalogIntent.MenuClicked -> sendEffect(CatalogEffect.OpenMenu)
            CatalogIntent.RetryClicked -> loadProducts()
            CatalogIntent.RefreshPulled -> refreshProducts()
        }
    }

    private fun loadProducts() {
        // Tocar «Reintentar» dos veces no lanza dos cargas en paralelo.
        loadJob?.cancel()
        setState { loadStarted() }
        loadJob = viewModelScope.launch {
            when (val result = getProducts()) {
                is DataResult.Success -> setState { productsLoaded(result.data) }
                is DataResult.Failure -> setState { loadFailed(result.error) }
            }
        }
    }

    /**
     * Baja el listado de nuevo sin sacar el actual de la pantalla. Si falla, el
     * listado queda como estaba y se avisa con un mensaje.
     */
    private fun refreshProducts() {
        if (currentState.isRefreshing) return
        loadJob?.cancel()
        setState { refreshStarted() }
        loadJob = viewModelScope.launch {
            when (val result = getProducts()) {
                is DataResult.Success -> setState { productsRefreshed(result.data) }
                is DataResult.Failure -> {
                    setState { refreshFailed() }
                    sendEffect(CatalogEffect.ShowError(result.error))
                }
            }
        }
    }

    /** Las cantidades llegan solas con cada cambio del carrito, también los hechos en la pantalla del carrito. */
    private fun loadCartQuantities() {
        observeCartQuantities()
            .onEach { result ->
                when (result) {
                    is DataResult.Success -> setState { cartQuantitiesChanged(result.data) }
                    is DataResult.Failure -> sendEffect(CatalogEffect.ShowError(result.error))
                }
            }
            .launchIn(viewModelScope)
    }

    private fun updateCart(update: suspend () -> DataResult<Unit>) {
        viewModelScope.launch {
            val result = update()
            if (result is DataResult.Failure) sendEffect(CatalogEffect.ShowError(result.error))
        }
    }
}
