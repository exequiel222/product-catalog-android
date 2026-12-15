package dev.exequiel.catalog.feature.settings.testing

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository

/**
 * Preferencias en memoria. Cuenta cuántas veces se aplicó cada una: aplicar
 * recrea la pantalla. Con [error] distinto de null, guardar falla con ese error.
 */
class FakeSettingsRepository(
    var language: AppLanguageModel = AppLanguageModel.SYSTEM,
    var themeMode: ThemeModeModel = ThemeModeModel.SYSTEM,
    var error: AppError? = null,
) : SettingsRepository {

    var applyCount = 0
        private set

    override suspend fun getLanguage() = language

    override suspend fun setLanguage(language: AppLanguageModel) {
        error?.let { throw AppException(it) }
        this.language = language
        applyCount++
    }

    override suspend fun getThemeMode() = themeMode

    override suspend fun setThemeMode(themeMode: ThemeModeModel) {
        error?.let { throw AppException(it) }
        this.themeMode = themeMode
        applyCount++
    }

    override suspend fun restoreThemeMode() = Unit
}
