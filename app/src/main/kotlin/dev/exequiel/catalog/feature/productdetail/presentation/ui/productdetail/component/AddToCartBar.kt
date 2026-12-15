package dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseQuantityStepper
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme

/**
 * La barra de abajo del detalle: «Agregar al carrito» si el producto no está; si
 * está, cuántas unidades hay con sus controles − cantidad +. Mide lo mismo en los
 * dos casos, así el contenido no salta al agregar.
 */
@Composable
fun AddToCartBar(
    productTitle: String,
    quantityInCart: Int,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (quantityInCart == 0) {
                Button(onClick = onAddClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.product_detail_add_to_cart))
                }
            } else {
                Text(
                    text = stringResource(R.string.product_detail_in_cart),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                BaseQuantityStepper(
                    quantity = quantityInCart,
                    itemName = productTitle,
                    onDecreaseClick = onRemoveClick,
                    onIncreaseClick = onAddClick,
                )
            }
        }
    }
}

@Preview
@Composable
private fun AddToCartBarPreview() {
    CatalogTheme {
        AddToCartBar(productTitle = "Anillo", quantityInCart = 0, onAddClick = {}, onRemoveClick = {})
    }
}

@Preview
@Composable
private fun AddToCartBarInCartPreview() {
    CatalogTheme {
        AddToCartBar(productTitle = "Anillo", quantityInCart = 2, onAddClick = {}, onRemoveClick = {})
    }
}
