package dev.exequiel.catalog.core.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
 * Una pantalla sin contenido (vacía, sin resultados o con error): ícono, mensaje
 * y, si el usuario puede hacer algo, la acción. Así lo recomienda Material para
 * los estados vacíos, y todas las pantallas los muestran igual.
 */
@Composable
fun BaseMessageView(
    @DrawableRes icon: Int,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}

@Preview(showBackground = true)
@Composable
private fun BaseMessageViewPreview() {
    CatalogTheme {
        BaseMessageView(icon = R.drawable.ic_error, message = stringResource(R.string.error_unknown)) {
            OutlinedButton(onClick = {}) { Text(stringResource(R.string.action_retry)) }
        }
    }
}
