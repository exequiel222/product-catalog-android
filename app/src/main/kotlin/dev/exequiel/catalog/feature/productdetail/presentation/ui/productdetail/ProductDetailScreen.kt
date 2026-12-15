package dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.product_detail_title)) },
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(16.dp),
        )
        Text(
            text = product.category.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = product.price.toDisplayText(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = product.description, style = MaterialTheme.typography.bodyLarge)
    }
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
