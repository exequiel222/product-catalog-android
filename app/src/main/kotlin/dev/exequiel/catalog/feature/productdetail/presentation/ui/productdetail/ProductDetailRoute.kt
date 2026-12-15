package dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.core.presentation.BaseObserveEffects
import dev.exequiel.catalog.core.presentation.messageRes
import dev.exequiel.catalog.feature.productdetail.navigation.ProductDetailRouter
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailEffect
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con la pantalla y traduce los efectos a navegación y mensajes. */
@Composable
fun ProductDetailRoute(
    router: ProductDetailRouter,
    viewModel: ProductDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    BaseObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            ProductDetailEffect.GoBack -> router.goBack()
            ProductDetailEffect.OpenCart -> router.openCart()
            // En su propia corrutina: showSnackbar espera a que el mensaje se vaya.
            is ProductDetailEffect.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(resources.getString(effect.error.messageRes()))
            }
        }
    }

    ProductDetailScreen(state = state, onIntent = viewModel::onIntent, snackbarHostState = snackbarHostState)
}
