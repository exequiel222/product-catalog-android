package dev.exequiel.catalog.feature.cart.presentation.ui.cart.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.core.presentation.toDisplayText
import dev.exequiel.catalog.feature.cart.domain.model.CartModel
import dev.exequiel.catalog.feature.cart.presentation.ui.CartPreviewData

/** La barra de abajo: cuántas unidades hay y cuánto suman. */
@Composable
fun CartSummary(cart: CartModel, modifier: Modifier = Modifier) {
    // BottomAppBar ya trae el color, el alto y el margen de la barra de navegación.
    BottomAppBar(modifier = modifier, contentPadding = PaddingValues(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = pluralStringResource(R.plurals.cart_item_count, cart.totalQuantity, cart.totalQuantity),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.cart_total),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = cart.total.toDisplayText(),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Preview
@Composable
private fun CartSummaryPreview() {
    CatalogTheme {
        CartSummary(cart = CartPreviewData.cart)
    }
}
