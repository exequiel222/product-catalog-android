package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.AppError

/**
 * El estado de un contenido que se carga. Es uno solo a la vez: no puede estar
 * cargando y en error al mismo tiempo.
 */
sealed interface ContentState<out T> {
    data object Loading : ContentState<Nothing>

    data object Empty : ContentState<Nothing>

    data class Error(val error: AppError) : ContentState<Nothing>

    data class Content<out T>(val data: T) : ContentState<T>
}

/** El dato si ya está cargado; `null` en cualquier otro estado. */
val <T> ContentState<T>.dataOrNull: T?
    get() = (this as? ContentState.Content)?.data

/** Una lista vacía es [ContentState.Empty]; así la pantalla no tiene que decidirlo. */
fun <T> List<T>.toContentState(): ContentState<List<T>> =
    if (isEmpty()) ContentState.Empty else ContentState.Content(this)
