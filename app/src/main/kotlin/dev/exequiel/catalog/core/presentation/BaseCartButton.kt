package dev.exequiel.catalog.core.presentation

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme

/**
 * El ícono del carrito para la barra superior, con las unidades que tiene. Está en
 * `core` porque lo muestran varias features y ninguna puede usar la UI de otra.
 */
@Composable
fun BaseCartButton(itemCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        BadgedBox(badge = { if (itemCount > 0) Badge { Text(itemCount.toString()) } }) {
            Icon(
                painter = painterResource(R.drawable.ic_shopping_cart),
                contentDescription = pluralStringResource(R.plurals.cart_button_description, itemCount, itemCount),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BaseCartButtonPreview() {
    CatalogTheme {
        BaseCartButton(itemCount = 3, onClick = {})
    }
}
