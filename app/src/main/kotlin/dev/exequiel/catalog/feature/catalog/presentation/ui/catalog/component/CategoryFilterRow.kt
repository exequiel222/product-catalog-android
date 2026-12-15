package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel

/** «Todas» más una opción por categoría. Se elige una sola a la vez. */
@Composable
fun CategoryFilterRow(
    categories: List<CategoryModel>,
    selectedCategory: CategoryModel?,
    onCategorySelect: (CategoryModel?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            CategoryChip(
                label = stringResource(R.string.catalog_category_all),
                selected = selectedCategory == null,
                onClick = { onCategorySelect(null) },
            )
        }
        items(categories, key = { it.name }) { category ->
            CategoryChip(
                label = category.displayName,
                selected = category == selectedCategory,
                onClick = { onCategorySelect(category) },
            )
        }
    }
}

/** El chip seleccionado lleva el check, como pide Material para los filtros. */
@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}
