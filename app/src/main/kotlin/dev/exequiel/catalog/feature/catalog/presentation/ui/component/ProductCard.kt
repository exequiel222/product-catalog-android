package dev.exequiel.catalog.feature.catalog.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseQuantityStepper
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.core.presentation.toDisplayText
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.presentation.ui.CatalogPreviewData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCard(
    product: ProductModel,
    quantityInCart: Int,
    onClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    onRemoveFromCartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Las fotos son de producto sobre fondo blanco: el blanco evita bordes raros en modo oscuro.
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(4.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 4.dp),
                )
                Text(
                    text = product.category.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.price.toDisplayText(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.weight(1f))
                    CartControl(
                        productTitle = product.title,
                        quantity = quantityInCart,
                        onAddClick = onAddToCartClick,
                        onRemoveClick = onRemoveFromCartClick,
                    )
                }
            }
        }
    }
}

/** «Agregar» si el producto no está en el carrito; si está, sus controles − cantidad +. */
@Composable
private fun CartControl(
    productTitle: String,
    quantity: Int,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    if (quantity == 0) {
        val description = stringResource(R.string.catalog_add_to_cart_description, productTitle)
        FilledTonalButton(
            onClick = onAddClick,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            // En una lista hay muchos «Agregar»: el lector de pantalla dice cuál.
            modifier = Modifier.semantics { contentDescription = description },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.catalog_add_to_cart))
        }
    } else {
        BaseQuantityStepper(
            quantity = quantity,
            itemName = productTitle,
            onDecreaseClick = onRemoveClick,
            onIncreaseClick = onAddClick,
        )
    }
}

@Preview
@Composable
private fun ProductCardPreview() {
    CatalogTheme {
        ProductCard(
            product = CatalogPreviewData.products.first(),
            quantityInCart = 0,
            onClick = {},
            onAddToCartClick = {},
            onRemoveFromCartClick = {},
        )
    }
}

@Preview
@Composable
private fun ProductCardInCartPreview() {
    CatalogTheme {
        ProductCard(
            product = CatalogPreviewData.products.first(),
            quantityInCart = 2,
            onClick = {},
            onAddToCartClick = {},
            onRemoveFromCartClick = {},
        )
    }
}
