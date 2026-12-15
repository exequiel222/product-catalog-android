package dev.exequiel.catalog.feature.settings.presentation.settings

import androidx.lifecycle.viewModelScope
import dev.exequiel.catalog.core.domain.DataResult
import dev.exequiel.catalog.core.domain.invoke
import dev.exequiel.catalog.core.presentation.BaseMviViewModel
import dev.exequiel.catalog.feature.settings.domain.usecase.GetSettingsUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetLanguageUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetThemeModeUseCase
import kotlinx.coroutines.launch

/**
 * El estado del menú. Vive en la Activity y no en una pantalla: cambiar el idioma
 * o el modo recrea la Activity, y el menú tiene que seguir mostrando lo elegido.
 */
class SettingsViewModel(
    private val getSettings: GetSettingsUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val setThemeMode: SetThemeModeUseCase,
) : BaseMviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    init {
        viewModelScope.launch {
            val result = getSettings()
            if (result is DataResult.Success) setState { settingsLoaded(result.data) }
        }
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.LanguageSelected -> {
                // Elegir lo que ya está no hace nada: aplicarlo de nuevo recrearía la pantalla.
                if (intent.language == currentState.language) return
                viewModelScope.launch {
                    when (val result = setLanguage(intent.language)) {
                        is DataResult.Success -> setState { languageChanged(intent.language) }
                        is DataResult.Failure -> setState { changeFailed(result.error) }
                    }
                }
            }
            is SettingsIntent.ThemeModeSelected -> {
                if (intent.themeMode == currentState.themeMode) return
                viewModelScope.launch {
                    when (val result = setThemeMode(intent.themeMode)) {
                        is DataResult.Success -> setState { themeModeChanged(intent.themeMode) }
                        is DataResult.Failure -> setState { changeFailed(result.error) }
                    }
                }
            }
        }
    }
}
