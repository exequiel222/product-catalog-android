package dev.exequiel.catalog.feature.cart.presentation.ui.cart.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseQuantityStepper
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.core.presentation.toDisplayText
import dev.exequiel.catalog.feature.cart.domain.model.CartItemModel
import dev.exequiel.catalog.feature.cart.presentation.ui.CartPreviewData

@Composable
fun CartItemRow(
    item: CartItemModel,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val product = item.product
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Las fotos son de producto sobre fondo blanco: el blanco evita bordes raros en modo oscuro.
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(4.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                    )
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = stringResource(R.string.cart_delete_item_description, product.title),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.cart_unit_price, product.price.toDisplayText()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.subtotal.toDisplayText(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.weight(1f))
                    BaseQuantityStepper(
                        quantity = item.quantity,
                        itemName = product.title,
                        onDecreaseClick = onRemoveClick,
                        onIncreaseClick = onAddClick,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CartItemRowPreview() {
    CatalogTheme {
        CartItemRow(item = CartPreviewData.cart.items.last(), onAddClick = {}, onRemoveClick = {}, onDeleteClick = {})
    }
}
