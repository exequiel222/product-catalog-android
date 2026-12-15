package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.core.presentation.BaseObserveEffects
import dev.exequiel.catalog.core.presentation.messageRes
import dev.exequiel.catalog.feature.catalog.navigation.CatalogRouter
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogEffect
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con la pantalla y traduce los efectos a navegación y mensajes. */
@Composable
fun CatalogRoute(
    router: CatalogRouter,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    BaseObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is CatalogEffect.OpenProductDetail -> router.openProductDetail(effect.productId)
            CatalogEffect.OpenCart -> router.openCart()
            CatalogEffect.OpenMenu -> router.openMenu()
            // En su propia corrutina: showSnackbar espera a que el mensaje se vaya, y
            // los efectos que vengan detrás no tienen que esperarlo.
            is CatalogEffect.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(resources.getString(effect.error.messageRes()))
            }
        }
    }

    CatalogScreen(state = state, onIntent = viewModel::onIntent, snackbarHostState = snackbarHostState)
}
