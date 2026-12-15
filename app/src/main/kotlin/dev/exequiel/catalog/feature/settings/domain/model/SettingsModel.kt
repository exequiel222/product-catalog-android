package dev.exequiel.catalog.feature.settings.domain.model

/** Lo que el usuario eligió en el menú. */
data class SettingsModel(
    val language: AppLanguageModel,
    val themeMode: ThemeModeModel,
)
