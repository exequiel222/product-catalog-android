package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseContentStateLayout
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogIntent
import dev.exequiel.catalog.feature.catalog.presentation.catalog.CatalogState
import dev.exequiel.catalog.feature.catalog.presentation.ui.CatalogPreviewData
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.CategoryFilterRow
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.NoResultsView
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component.SearchField
import dev.exequiel.catalog.feature.catalog.presentation.ui.component.ProductCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogState,
    onIntent: (CatalogIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.catalog_title)) },
                actions = {
                    CartButton(
                        itemCount = state.cartItemCount,
                        onClick = { onIntent(CatalogIntent.CartClicked) },
                    )
                },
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
                    onQueryChange = { onIntent(CatalogIntent.QueryChanged(it)) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                CategoryFilterRow(
                    categories = state.categories,
                    selectedCategory = state.filter.category,
                    onCategorySelect = { onIntent(CatalogIntent.CategorySelected(it)) },
                )
                if (state.hasNoResults) {
                    NoResultsView(onClearFiltersClick = { onIntent(CatalogIntent.ClearFiltersClicked) })
                } else {
                    ProductList(state = state, onIntent = onIntent)
                }
            }
        }
    }
}

@Composable
private fun CartButton(itemCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        BadgedBox(badge = { if (itemCount > 0) Badge { Text(itemCount.toString()) } }) {
            Icon(
                painter = painterResource(R.drawable.ic_shopping_cart),
                contentDescription = pluralStringResource(R.plurals.catalog_cart_description, itemCount, itemCount),
            )
        }
    }
}

@Composable
private fun ProductList(
    state: CatalogState,
    onIntent: (CatalogIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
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
