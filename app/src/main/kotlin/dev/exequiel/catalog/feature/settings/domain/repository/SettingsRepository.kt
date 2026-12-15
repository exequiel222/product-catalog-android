package dev.exequiel.catalog.feature.settings.domain.repository

import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel

/**
 * Las preferencias del usuario. Guardar una también la aplica: la app cambia de
 * idioma o de modo en el momento.
 */
interface SettingsRepository {
    suspend fun getLanguage(): AppLanguageModel

    suspend fun setLanguage(language: AppLanguageModel)

    suspend fun getThemeMode(): ThemeModeModel

    suspend fun setThemeMode(themeMode: ThemeModeModel)

    /** Aplica el modo guardado. Va al arrancar la app, antes de mostrar la primera pantalla. */
    suspend fun restoreThemeMode()
}
