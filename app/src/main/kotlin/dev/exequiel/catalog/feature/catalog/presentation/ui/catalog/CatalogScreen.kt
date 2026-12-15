package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseCartButton
import dev.exequiel.catalog.core.presentation.BaseContentStateLayout
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogIntent
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogState
import dev.exequiel.catalog.feature.catalog.presentation.ui.CatalogPreviewData
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.CategoryFilterRow
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.NoResultsView
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.SearchField
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.SortMenuButton
import dev.exequiel.catalog.feature.catalog.presentation.ui.component.ProductCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogState,
    onIntent: (CatalogIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    // La barra superior se tiñe cuando la grilla pasa por debajo, como pide Material.
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    // Con otro filtro u orden la grilla vuelve arriba: si no, se vería la mitad de otra lista.
    // Se hace al cambiarlos y no al componer, así volver del detalle conserva la posición.
    // Espera un cuadro: la grilla sigue por clave al producto que estaba primero, y si
    // se sube antes de que se componga la lista nueva, termina mostrándolo donde quedó.
    val onFilterIntent: (CatalogIntent) -> Unit = { intent ->
        onIntent(intent)
        scope.launch {
            withFrameNanos { }
            gridState.scrollToItem(0)
        }
    }
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.catalog_title)) },
                navigationIcon = {
                    IconButton(onClick = { onIntent(CatalogIntent.MenuClicked) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_menu),
                            contentDescription = stringResource(R.string.catalog_open_menu),
                        )
                    }
                },
                actions = {
                    SortMenuButton(
                        selected = state.sort,
                        onSortSelect = { onFilterIntent(CatalogIntent.SortSelected(it)) },
                    )
                    BaseCartButton(
                        itemCount = state.cartItemCount,
                        onClick = { onIntent(CatalogIntent.CartClicked) },
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        BaseContentStateLayout(
            state = state.products,
            onRetry = { onIntent(CatalogIntent.RetryClicked) },
            emptyMessage = stringResource(R.string.catalog_empty_message),
            // Con el teclado abierto el contenido se achica en lugar de quedar tapado.
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SearchField(
                    query = state.filter.query,
                    onQueryChange = { onFilterIntent(CatalogIntent.QueryChanged(it)) },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
                CategoryFilterRow(
                    categories = state.categories,
                    selectedCategory = state.filter.category,
                    onCategorySelect = { onFilterIntent(CatalogIntent.CategorySelected(it)) },
                )
                // Deslizar hacia abajo con la grilla arriba de todo vuelve a bajar el listado.
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(CatalogIntent.RefreshPulled) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.hasNoResults) {
                        NoResultsView(onClearFiltersClick = { onFilterIntent(CatalogIntent.ClearFiltersClicked) })
                    } else {
                        ProductGrid(state = state, gridState = gridState, onIntent = onIntent)
                    }
                }
            }
        }
    }
}

/** Dos columnas en un teléfono y más en pantallas anchas: cada tarjeta mide al menos 160 dp. */
@Composable
private fun ProductGrid(
    state: CatalogState,
    gridState: LazyGridState,
    onIntent: (CatalogIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(state.visibleProducts, key = { it.id }) { product ->
            ProductCard(
                product = product,
                quantityInCart = state.quantityInCart(product.id),
                onClick = { onIntent(CatalogIntent.ProductClicked(product.id)) },
                onAddToCartClick = { onIntent(CatalogIntent.AddToCartClicked(product.id)) },
                onRemoveFromCartClick = { onIntent(CatalogIntent.RemoveFromCartClicked(product.id)) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    CatalogTheme {
        CatalogScreen(
            state = CatalogState(
                products = ContentState.Content(CatalogPreviewData.products),
                cartQuantities = mapOf(CatalogPreviewData.products.first().id to 2),
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenLoadingPreview() {
    CatalogTheme {
        CatalogScreen(state = CatalogState(), onIntent = {})
    }
}
