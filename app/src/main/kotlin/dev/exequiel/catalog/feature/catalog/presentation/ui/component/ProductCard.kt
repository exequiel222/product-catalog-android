package dev.exequiel.catalog.feature.catalog.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import dev.exequiel.catalog.core.presentation.theme.productImageBackground
import dev.exequiel.catalog.core.presentation.toDisplayText
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.presentation.ui.CatalogPreviewData

/**
 * Un producto de la grilla: la foto arriba, como recomienda Material para
 * catálogos, y abajo categoría, título, precio y el control del carrito. Tarjeta
 * con contorno y sin sombra: en una grilla, muchas sombras ensucian.
 */
@Composable
fun ProductCard(
    product: ProductModel,
    quantityInCart: Int,
    onClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    onRemoveFromCartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        // Las fotos son de producto sobre blanco: el tema les da ese fondo en los dos modos.
        AsyncImage(
            model = product.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.productImageBackground)
                .padding(12.dp),
        )
        Column(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = product.category.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Dos líneas siempre: las tarjetas de una fila quedan alineadas.
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = product.price.toDisplayText(),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(4.dp))
            CartControl(
                productTitle = product.title,
                quantity = quantityInCart,
                onAddClick = onAddToCartClick,
                onRemoveClick = onRemoveFromCartClick,
            )
        }
    }
}

/**
 * «Agregar» si el producto no está en el carrito; si está, sus controles − cantidad +.
 * Ocupa el mismo alto en los dos casos, así la grilla no salta al agregar.
 */
@Composable
private fun CartControl(
    productTitle: String,
    quantity: Int,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (quantity == 0) {
            val description = stringResource(R.string.catalog_add_to_cart_description, productTitle)
            OutlinedButton(
                onClick = onAddClick,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                // En una grilla hay muchos «Agregar»: el lector de pantalla dice cuál.
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = description },
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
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
}

@Preview(widthDp = 180)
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

@Preview(widthDp = 180)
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
