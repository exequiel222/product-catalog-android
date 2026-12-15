package dev.exequiel.catalog.feature.catalog.presentation.ui.productdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.core.presentation.BaseObserveEffects
import dev.exequiel.catalog.feature.catalog.navigation.CatalogRouter
import dev.exequiel.catalog.feature.catalog.presentation.productdetail.ProductDetailEffect
import dev.exequiel.catalog.feature.catalog.presentation.productdetail.ProductDetailViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con la pantalla y traduce los efectos a navegación. */
@Composable
fun ProductDetailRoute(
    router: CatalogRouter,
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
