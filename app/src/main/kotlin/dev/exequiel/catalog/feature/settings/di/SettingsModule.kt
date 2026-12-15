package dev.exequiel.catalog.feature.settings.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.exequiel.catalog.feature.settings.data.SettingsRepositoryImpl
import dev.exequiel.catalog.feature.settings.data.settingsDataStore
import dev.exequiel.catalog.feature.settings.domain.repository.SettingsRepository
import dev.exequiel.catalog.feature.settings.domain.usecase.GetSettingsUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.RestoreThemeModeUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetLanguageUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetThemeModeUseCase
import dev.exequiel.catalog.feature.settings.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
    single<DataStore<Preferences>> { get<Context>().settingsDataStore }
    singleOf(::SettingsRepositoryImpl) { bind<SettingsRepository>() }

    factoryOf(::GetSettingsUseCase)
    factoryOf(::SetLanguageUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::RestoreThemeModeUseCase)

    viewModelOf(::SettingsViewModel)
}
