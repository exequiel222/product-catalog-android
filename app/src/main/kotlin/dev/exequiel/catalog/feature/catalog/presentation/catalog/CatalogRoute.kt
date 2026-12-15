package dev.exequiel.catalog.feature.catalog.presentation.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.core.presentation.BaseObserveEffects
import dev.exequiel.catalog.feature.catalog.navigation.CatalogRouter
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con la pantalla y traduce los efectos a navegación. */
@Composable
fun CatalogRoute(
    router: CatalogRouter,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BaseObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is CatalogEffect.OpenProductDetail -> router.openProductDetail(effect.productId)
        }
    }

    CatalogScreen(state = state, onIntent = viewModel::onIntent)
}
