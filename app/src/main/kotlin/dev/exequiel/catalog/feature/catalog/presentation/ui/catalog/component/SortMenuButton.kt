package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.catalog.domain.model.ProductSortModel

/**
 * El botón «Ordenar» de la barra superior: abre un menú de Material con los
 * órdenes posibles y marca el elegido. Si hay un orden distinto del de la API,
 * su nombre lo anuncia TalkBack junto con el botón.
 */
@Composable
fun SortMenuButton(
    selected: ProductSortModel,
    onSortSelect: (ProductSortModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    // El menú abierto es estado de la vista, no del catálogo: no pasa por el ViewModel.
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.catalog_sort_description, stringResource(selected.label)),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ProductSortModel.entries.forEach { sort ->
                val isSelected = sort == selected
                DropdownMenuItem(
                    text = { Text(stringResource(sort.label)) },
                    onClick = {
                        expanded = false
                        onSortSelect(sort)
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(painterResource(R.drawable.ic_check), contentDescription = null) }
                    } else {
                        null
                    },
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        this.selected = isSelected
                    },
                )
            }
        }
    }
}

@get:StringRes
private val ProductSortModel.label: Int
    get() = when (this) {
        ProductSortModel.DEFAULT -> R.string.catalog_sort_default
        ProductSortModel.PRICE_LOW_TO_HIGH -> R.string.catalog_sort_price_low_to_high
        ProductSortModel.PRICE_HIGH_TO_LOW -> R.string.catalog_sort_price_high_to_low
        ProductSortModel.NAME_A_TO_Z -> R.string.catalog_sort_name_a_to_z
        ProductSortModel.NAME_Z_TO_A -> R.string.catalog_sort_name_z_to_a
    }

@Preview
@Composable
private fun SortMenuButtonPreview() {
    CatalogTheme {
        SortMenuButton(selected = ProductSortModel.PRICE_LOW_TO_HIGH, onSortSelect = {})
    }
}
