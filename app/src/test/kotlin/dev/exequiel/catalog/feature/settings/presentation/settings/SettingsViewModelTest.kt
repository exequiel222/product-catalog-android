package dev.exequiel.catalog.feature.settings.presentation.settings

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel
import dev.exequiel.catalog.feature.settings.domain.usecase.GetSettingsUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetLanguageUseCase
import dev.exequiel.catalog.feature.settings.domain.usecase.SetThemeModeUseCase
import dev.exequiel.catalog.feature.settings.testing.FakeSettingsRepository
import dev.exequiel.catalog.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository(
        language = AppLanguageModel.ENGLISH,
        themeMode = ThemeModeModel.DARK,
    )

    private fun createViewModel() = SettingsViewModel(
        getSettings = GetSettingsUseCase(repository),
        setLanguage = SetLanguageUseCase(repository),
        setThemeMode = SetThemeModeUseCase(repository),
    )

    @Test
    fun `the menu shows what the user chose before`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(AppLanguageModel.ENGLISH, viewModel.state.value.language)
        assertEquals(ThemeModeModel.DARK, viewModel.state.value.themeMode)
    }

    @Test
    fun `choosing a language and a theme saves them and marks them`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(SettingsIntent.LanguageSelected(AppLanguageModel.SPANISH))
        viewModel.onIntent(SettingsIntent.ThemeModeSelected(ThemeModeModel.LIGHT))
        advanceUntilIdle()

        assertEquals(AppLanguageModel.SPANISH, repository.language)
        assertEquals(ThemeModeModel.LIGHT, repository.themeMode)
        assertEquals(AppLanguageModel.SPANISH, viewModel.state.value.language)
        assertEquals(ThemeModeModel.LIGHT, viewModel.state.value.themeMode)
    }

    @Test
    fun `choosing what is already chosen does not apply it again`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onIntent(SettingsIntent.LanguageSelected(AppLanguageModel.ENGLISH))
        viewModel.onIntent(SettingsIntent.ThemeModeSelected(ThemeModeModel.DARK))
        advanceUntilIdle()

        assertEquals(0, repository.applyCount)
    }

    @Test
    fun `if it cannot be saved the previous choice stays marked and the error shows until the next change`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.error = AppError.Unknown(IllegalStateException("disco lleno"))

        viewModel.onIntent(SettingsIntent.ThemeModeSelected(ThemeModeModel.LIGHT))
        advanceUntilIdle()

        assertEquals(ThemeModeModel.DARK, viewModel.state.value.themeMode)
        assertEquals(repository.error, viewModel.state.value.error)

        repository.error = null
        viewModel.onIntent(SettingsIntent.ThemeModeSelected(ThemeModeModel.LIGHT))
        advanceUntilIdle()

        assertEquals(ThemeModeModel.LIGHT, viewModel.state.value.themeMode)
        assertNull(viewModel.state.value.error)
    }
}
