package dev.exequiel.catalog.feature.settings.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.settings.domain.model.SettingsModel
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository

/** El idioma y el modo que eligió el usuario. */
class GetSettingsUseCase(
    private val settingsRepository: SettingsRepository,
) : BaseUseCase<Unit, SettingsModel>() {

    override suspend fun execute(params: Unit) = SettingsModel(
        language = settingsRepository.getLanguage(),
        themeMode = settingsRepository.getThemeMode(),
    )
}
