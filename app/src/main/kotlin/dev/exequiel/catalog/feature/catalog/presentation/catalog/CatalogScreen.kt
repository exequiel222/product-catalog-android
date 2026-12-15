package dev.exequiel.catalog.feature.catalog.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.BaseContentStateLayout
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.catalog.domain.model.Product
import dev.exequiel.catalog.feature.catalog.presentation.CatalogPreviewData
import dev.exequiel.catalog.feature.catalog.presentation.catalog.component.CategoryFilterRow
import dev.exequiel.catalog.feature.catalog.presentation.catalog.component.NoResultsView
import dev.exequiel.catalog.feature.catalog.presentation.catalog.component.SearchField
import dev.exequiel.catalog.feature.catalog.presentation.component.ProductCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogState,
    onIntent: (CatalogIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.catalog_title)) }) },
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
                    ProductList(
                        products = state.visibleProducts,
                        onProductClick = { onIntent(CatalogIntent.ProductClicked(it.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductList(
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(product = product, onClick = { onProductClick(product) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    CatalogTheme {
        CatalogScreen(
            state = CatalogState(products = ContentState.Content(CatalogPreviewData.products)),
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
