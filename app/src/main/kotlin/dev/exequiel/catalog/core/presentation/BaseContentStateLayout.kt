package dev.exequiel.catalog.core.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme

/**
 * Dibuja la carga, el vacío y el error (con reintento) igual en todas las pantallas,
 * y delega en [content] sólo cuando hay datos. [emptyAction] es lo que el usuario
 * puede hacer cuando no hay nada, por ejemplo volver a los productos.
 */
@Composable
fun <T> BaseContentStateLayout(
    state: ContentState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    emptyMessage: String = stringResource(R.string.content_empty_message),
    @DrawableRes emptyIcon: Int = R.drawable.ic_search,
    emptyAction: (@Composable () -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state) {
            ContentState.Loading -> BaseLoadingView(Modifier.align(Alignment.Center))
            ContentState.Empty -> BaseMessageView(
                icon = emptyIcon,
                message = emptyMessage,
                action = emptyAction,
                modifier = Modifier.align(Alignment.Center),
            )
            is ContentState.Error -> BaseErrorView(state.error, onRetry, Modifier.align(Alignment.Center))
            is ContentState.Content -> content(state.data)
        }
    }
}

@Composable
private fun BaseLoadingView(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.content_loading)
    CircularProgressIndicator(modifier = modifier.semantics { contentDescription = description })
}

@Composable
private fun BaseErrorView(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    BaseMessageView(
        icon = error.iconRes(),
        message = stringResource(error.messageRes()),
        modifier = modifier,
    ) {
        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BaseErrorPreview() {
    CatalogTheme {
        BaseContentStateLayout<Unit>(state = ContentState.Error(AppError.Network), onRetry = {}) {}
    }
}

@Preview(showBackground = true)
@Composable
private fun BaseEmptyPreview() {
    CatalogTheme {
        BaseContentStateLayout<Unit>(state = ContentState.Empty, onRetry = {}) {}
    }
}
