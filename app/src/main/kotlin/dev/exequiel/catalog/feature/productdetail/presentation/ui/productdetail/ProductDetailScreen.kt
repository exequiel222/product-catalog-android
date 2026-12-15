package dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseCartButton
import dev.exequiel.catalog.core.presentation.BaseContentStateLayout
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.dataOrNull
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.core.presentation.theme.productImageBackground
import dev.exequiel.catalog.core.presentation.toDisplayText
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailIntent
import dev.exequiel.catalog.feature.productdetail.presentation.productdetail.ProductDetailState
import dev.exequiel.catalog.feature.productdetail.presentation.ui.ProductDetailPreviewData
import dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail.component.AddToCartBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    state: ProductDetailState,
    onIntent: (ProductDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    // La barra superior se tiñe cuando el contenido pasa por debajo, como pide Material.
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.product_detail_title)) },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = { onIntent(ProductDetailIntent.BackClicked) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    BaseCartButton(
                        itemCount = state.cartItemCount,
                        onClick = { onIntent(ProductDetailIntent.CartClicked) },
                    )
                },
            )
        },
        bottomBar = {
            // Sólo con el producto cargado: sin producto no hay nada que agregar.
            state.product.dataOrNull?.let { product ->
                AddToCartBar(
                    productTitle = product.title,
                    quantityInCart = state.quantityInCart,
                    onAddClick = { onIntent(ProductDetailIntent.AddToCartClicked) },
                    onRemoveClick = { onIntent(ProductDetailIntent.RemoveFromCartClicked) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        BaseContentStateLayout(
            state = state.product,
            onRetry = { onIntent(ProductDetailIntent.RetryClicked) },
            modifier = Modifier.padding(padding),
        ) { product ->
            ProductDetailContent(product = product)
        }
    }
}

@Composable
private fun ProductDetailContent(product: ProductDetailModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // La foto a lo ancho, como vidriera: el producto es lo primero que se ve.
        AsyncImage(
            model = product.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(MaterialTheme.colorScheme.productImageBackground)
                .padding(32.dp),
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProductDetailInfo(product)
        }
    }
}

/** Categoría, título, precio y descripción; va dentro de la columna del detalle. */
@Composable
private fun ColumnScope.ProductDetailInfo(product: ProductDetailModel) {
    Text(
        text = product.category.displayName.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
    )
    Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
    Text(
        text = product.price.toDisplayText(),
        style = MaterialTheme.typography.headlineMedium,
    )
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    Text(
        text = stringResource(R.string.product_detail_description),
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        text = product.description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailScreenPreview() {
    CatalogTheme {
        ProductDetailScreen(
            state = ProductDetailState(product = ContentState.Content(ProductDetailPreviewData.product)),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailScreenInCartPreview() {
    CatalogTheme {
        ProductDetailScreen(
            state = ProductDetailState(
                product = ContentState.Content(ProductDetailPreviewData.product),
                cartQuantities = mapOf(ProductDetailPreviewData.product.id to 2),
            ),
            onIntent = {},
        )
    }
}
