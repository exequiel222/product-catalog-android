package dev.exequiel.catalog.feature.settings.presentation.settings

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel

data class SettingsState(
    val language: AppLanguageModel = AppLanguageModel.SYSTEM,
    val themeMode: ThemeModeModel = ThemeModeModel.SYSTEM,
    /** La última elección no se pudo guardar. Se muestra en el menú. */
    val error: AppError? = null,
)

/** Lo que hizo el usuario en el menú. */
sealed interface SettingsIntent {
    data class LanguageSelected(val language: AppLanguageModel) : SettingsIntent

    data class ThemeModeSelected(val themeMode: ThemeModeModel) : SettingsIntent
}

/**
 * El menú no tiene efectos de una sola vez: un cambio de idioma o de modo se ve
 * en toda la app, y un error queda en el estado.
 */
sealed interface SettingsEffect
