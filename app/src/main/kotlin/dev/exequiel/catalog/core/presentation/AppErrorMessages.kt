package dev.exequiel.catalog.core.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.domain.AppError

/** El mensaje que ve el usuario. Sumar un caso a [AppError] obliga a darle uno acá. */
@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.Network -> R.string.error_network
    AppError.Unauthorized -> R.string.error_unauthorized
    AppError.NotFound -> R.string.error_not_found
    is AppError.Server -> R.string.error_server
    is AppError.Unknown -> R.string.error_unknown
}

/** El ícono que acompaña al mensaje: sin conexión es distinto de un error del servidor. */
@DrawableRes
fun AppError.iconRes(): Int = when (this) {
    AppError.Network -> R.drawable.ic_cloud_off
    AppError.Unauthorized, AppError.NotFound, is AppError.Server, is AppError.Unknown -> R.drawable.ic_error
}
