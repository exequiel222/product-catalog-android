package dev.exequiel.catalog.feature.catalog.presentation.catalog

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.catalog.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val getProducts: GetProductsUseCase,
) : BaseMviViewModel<CatalogState, CatalogIntent, CatalogEffect>(CatalogState()) {

    private var loadJob: Job? = null

    init {
        // La carga inicial vive acá: corre una vez y sobrevive a la rotación.
        loadProducts()
    }

    override fun onIntent(intent: CatalogIntent) {
        when (intent) {
            is CatalogIntent.QueryChanged -> setState { queryChanged(intent.query) }
            is CatalogIntent.CategorySelected -> setState { categorySelected(intent.category) }
            CatalogIntent.ClearFiltersClicked -> setState { filtersCleared() }
            is CatalogIntent.ProductClicked -> sendEffect(CatalogEffect.OpenProductDetail(intent.productId))
            CatalogIntent.RetryClicked -> loadProducts()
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
}
