package dev.exequiel.catalog.feature.settings.domain.usecase

import dev.exequiel.catalog.core.domain.BaseUseCase
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository

/** Guarda y aplica el idioma. */
class SetLanguageUseCase(
    private val settingsRepository: SettingsRepository,
) : BaseUseCase<AppLanguageModel, Unit>() {

    override suspend fun execute(params: AppLanguageModel) = settingsRepository.setLanguage(params)
}
