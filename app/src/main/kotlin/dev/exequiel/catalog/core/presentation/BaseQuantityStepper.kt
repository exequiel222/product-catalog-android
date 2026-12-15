package dev.exequiel.catalog.core.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme

/**
 * Los controles − cantidad + de un producto. [itemName] completa lo que lee el
 * lector de pantalla («Quitar una unidad de …»), porque en una lista hay muchos
 * botones iguales.
 */
@Composable
fun BaseQuantityStepper(
    quantity: Int,
    itemName: String,
    onDecreaseClick: () -> Unit,
    onIncreaseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onDecreaseClick) {
            Icon(
                painter = painterResource(R.drawable.ic_remove),
                contentDescription = stringResource(R.string.action_decrease_quantity, itemName),
            )
        }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 24.dp),
        )
        IconButton(onClick = onIncreaseClick) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.action_increase_quantity, itemName),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BaseQuantityStepperPreview() {
    CatalogTheme {
        BaseQuantityStepper(quantity = 2, itemName = stringResource(R.string.app_name), onDecreaseClick = {}, onIncreaseClick = {})
    }
}
