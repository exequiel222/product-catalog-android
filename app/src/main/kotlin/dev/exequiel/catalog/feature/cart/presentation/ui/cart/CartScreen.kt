package dev.exequiel.catalog.feature.cart.presentation.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseContentStateLayout
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.core.presentation.dataOrNull
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.presentation.cart.CartIntent
import dev.exequiel.catalog.feature.cart.presentation.cart.CartState
import dev.exequiel.catalog.feature.cart.presentation.ui.CartPreviewData
import dev.exequiel.catalog.feature.cart.presentation.ui.cart.component.CartItemRow
import dev.exequiel.catalog.feature.cart.presentation.ui.cart.component.CartSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: CartState,
    onIntent: (CartIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    // La barra superior se tiñe cuando la lista pasa por debajo, como pide Material.
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cart_title)) },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = { onIntent(CartIntent.BackClicked) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (state.canClear) {
                        TextButton(onClick = { onIntent(CartIntent.ClearClicked) }) {
                            Text(stringResource(R.string.cart_clear))
                        }
                    }
                },
            )
        },
        bottomBar = { state.cart.dataOrNull?.let { CartSummary(cart = it) } },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        BaseContentStateLayout(
            state = state.cart,
            onRetry = { onIntent(CartIntent.RetryClicked) },
            emptyMessage = stringResource(R.string.cart_empty_message),
            emptyIcon = R.drawable.ic_shopping_cart,
            // Un carrito vacío no es un callejón sin salida: lleva de vuelta a los productos.
            emptyAction = {
                FilledTonalButton(onClick = { onIntent(CartIntent.BackClicked) }) {
                    Text(stringResource(R.string.cart_empty_action))
                }
            },
            modifier = Modifier.padding(padding),
        ) { cart ->
            CartItemList(cart = cart, onIntent = onIntent)
        }
    }

    if (state.isClearConfirmationVisible) {
        ClearCartDialog(
            onConfirm = { onIntent(CartIntent.ClearConfirmed) },
            onDismiss = { onIntent(CartIntent.ClearDismissed) },
        )
    }
}

@Composable
private fun CartItemList(cart: CartModel, onIntent: (CartIntent) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(cart.items, key = { it.product.id }) { item ->
            val productId = item.product.id
            CartItemRow(
                item = item,
                onAddClick = { onIntent(CartIntent.AddClicked(productId)) },
                onRemoveClick = { onIntent(CartIntent.RemoveClicked(productId)) },
                onDeleteClick = { onIntent(CartIntent.DeleteClicked(productId)) },
            )
        }
    }
}

@Composable
private fun ClearCartDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cart_clear_dialog_title)) },
        text = { Text(stringResource(R.string.cart_clear_dialog_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.cart_clear)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CartScreenPreview() {
    CatalogTheme {
        CartScreen(state = CartState(cart = ContentState.Content(CartPreviewData.cart)), onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun CartScreenEmptyPreview() {
    CatalogTheme {
        CartScreen(state = CartState(cart = ContentState.Empty), onIntent = {})
    }
}
