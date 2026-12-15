package dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.core.presentation.BaseObserveEffects
import dev.exequiel.catalog.feature.productdetail.navigation.ProductDetailRouter
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailEffect
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con la pantalla y traduce los efectos a navegación. */
@Composable
fun ProductDetailRoute(
    router: ProductDetailRouter,
    viewModel: ProductDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BaseObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            ProductDetailEffect.GoBack -> router.goBack()
        }
    }

    ProductDetailScreen(state = state, onIntent = viewModel::onIntent)
}
