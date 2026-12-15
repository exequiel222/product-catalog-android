package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.BaseMessageView

/** Hay productos, pero ninguno pasa el filtro. */
@Composable
fun NoResultsView(
    onClearFiltersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        BaseMessageView(
            icon = R.drawable.ic_search,
            message = stringResource(R.string.catalog_no_results_message),
        ) {
            OutlinedButton(onClick = onClearFiltersClick) {
                Text(stringResource(R.string.catalog_clear_filters))
            }
        }
    }
}
