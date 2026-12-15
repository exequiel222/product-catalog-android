package dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import dev.exequiel.catalog.R

/**
 * Un `TextField` con la forma, el alto y el color de la barra de búsqueda de
 * Material. No es el `SearchBar`: ese, cerrado, sólo abre una pantalla de
 * sugerencias, y acá el filtro se aplica sobre la grilla mientras se escribe.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    // La barra de búsqueda de Material no tiene línea inferior: la línea toma el
    // color del contenedor y no se ve.
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SearchBarDefaults.InputFieldHeight),
        placeholder = { Text(stringResource(R.string.catalog_search_placeholder)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.catalog_clear_search),
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = SearchBarDefaults.inputFieldShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedIndicatorColor = containerColor,
            unfocusedIndicatorColor = containerColor,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // «Buscar» sólo cierra el teclado: el filtro ya se aplicó.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}
