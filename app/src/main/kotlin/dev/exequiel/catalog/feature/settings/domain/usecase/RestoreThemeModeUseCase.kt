package dev.exequiel.catalog.feature.settings.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository

/** Aplica el modo guardado al arrancar la app. */
class RestoreThemeModeUseCase(
    private val settingsRepository: SettingsRepository,
) : BaseUseCase<Unit, Unit>() {

    override suspend fun execute(params: Unit) = settingsRepository.restoreThemeMode()
}
