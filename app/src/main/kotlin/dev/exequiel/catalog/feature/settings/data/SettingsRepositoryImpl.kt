package dev.exequiel.catalog.feature.settings.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/** Un solo archivo de preferencias para toda la app. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * El idioma lo guarda y lo aplica AppCompat (la API de Google para el idioma por
 * app): en Android 13 o superior lo guarda el sistema, que además lo muestra en
 * sus ajustes, y antes lo guarda AppCompat (ver el manifiesto). El modo claro u
 * oscuro lo aplica AppCompat, que cambia la configuración de la Activity: así los
 * colores de values-night siguen al modo elegido y no al del teléfono. Ese modo
 * se guarda en DataStore.
 *
 * AppCompatDelegate se llama desde el hilo principal: los ViewModels y el
 * arranque de la app ya corren ahí.
 */
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override suspend fun getLanguage(): AppLanguageModel {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return AppLanguageModel.SYSTEM
        return when (locales[0]?.language) {
            SPANISH_TAG -> AppLanguageModel.SPANISH
            ENGLISH_TAG -> AppLanguageModel.ENGLISH
            else -> AppLanguageModel.SYSTEM
        }
    }

    override suspend fun setLanguage(language: AppLanguageModel) {
        val locales = when (language) {
            AppLanguageModel.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
            AppLanguageModel.SPANISH -> LocaleListCompat.forLanguageTags(SPANISH_TAG)
            AppLanguageModel.ENGLISH -> LocaleListCompat.forLanguageTags(ENGLISH_TAG)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    override suspend fun getThemeMode(): ThemeModeModel =
        dataStore.data.first()[THEME_MODE_KEY]?.let(::themeModeOf) ?: ThemeModeModel.SYSTEM

    override suspend fun setThemeMode(themeMode: ThemeModeModel) {
        dataStore.edit { it[THEME_MODE_KEY] = themeMode.storedValue }
        AppCompatDelegate.setDefaultNightMode(themeMode.nightMode)
    }

    override suspend fun restoreThemeMode() {
        AppCompatDelegate.setDefaultNightMode(getThemeMode().nightMode)
    }

    private companion object {
        const val SPANISH_TAG = "es"
        const val ENGLISH_TAG = "en"
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")

        // Lo guardado es un texto propio y no el nombre del enum: renombrar el
        // enum no tiene que borrar la elección del usuario.
        val ThemeModeModel.storedValue: String
            get() = when (this) {
                ThemeModeModel.SYSTEM -> "system"
                ThemeModeModel.LIGHT -> "light"
                ThemeModeModel.DARK -> "dark"
            }

        fun themeModeOf(storedValue: String): ThemeModeModel? =
            ThemeModeModel.entries.firstOrNull { it.storedValue == storedValue }

        val ThemeModeModel.nightMode: Int
            get() = when (this) {
                ThemeModeModel.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                ThemeModeModel.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeModeModel.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            }
    }
}
