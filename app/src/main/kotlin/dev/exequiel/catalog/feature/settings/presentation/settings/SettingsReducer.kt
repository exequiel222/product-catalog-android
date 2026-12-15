package dev.exequiel.catalog.feature.settings.presentation.settings

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.SettingsModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel

// Transiciones del SettingsState. Funciones puras: reciben el estado y devuelven el nuevo.

internal fun SettingsState.settingsLoaded(settings: SettingsModel) =
    copy(language = settings.language, themeMode = settings.themeMode)

internal fun SettingsState.languageChanged(language: AppLanguageModel) = copy(language = language, error = null)

internal fun SettingsState.themeModeChanged(themeMode: ThemeModeModel) = copy(themeMode = themeMode, error = null)

internal fun SettingsState.changeFailed(error: AppError) = copy(error = error)
