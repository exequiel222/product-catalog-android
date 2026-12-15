package dev.exequiel.catalog.feature.settings.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository

/** Guarda y aplica el modo claro u oscuro. */
class SetThemeModeUseCase(
    private val settingsRepository: SettingsRepository,
) : BaseUseCase<ThemeModeModel, Unit>() {

    override suspend fun execute(params: ThemeModeModel) = settingsRepository.setThemeMode(params)
}
