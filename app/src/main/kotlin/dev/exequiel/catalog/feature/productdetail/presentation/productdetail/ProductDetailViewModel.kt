package dev.exequiel.catalog.feature.productdetail.presentation.productdetail

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.productdetail.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Recibe el id ya resuelto (el módulo de Koin lo saca de la ruta), así el ViewModel
 * no depende de la navegación y se testea sin Android.
 */
class ProductDetailViewModel(
    private val productId: Int,
    private val getProductDetail: GetProductDetailUseCase,
) : BaseMviViewModel<ProductDetailState, ProductDetailIntent, ProductDetailEffect>(ProductDetailState()) {

    private var loadJob: Job? = null

    init {
        loadProduct()
    }

    override fun onIntent(intent: ProductDetailIntent) {
        when (intent) {
            ProductDetailIntent.BackClicked -> sendEffect(ProductDetailEffect.GoBack)
            ProductDetailIntent.RetryClicked -> loadProduct()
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
}
