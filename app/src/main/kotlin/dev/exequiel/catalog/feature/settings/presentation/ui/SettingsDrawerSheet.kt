package dev.exequiel.catalog.feature.settings.presentation.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.messageRes
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme
import dev.exequiel.catalog.feature.settings.domain.model.AppLanguageModel
import dev.exequiel.catalog.feature.settings.domain.model.ThemeModeModel
import dev.exequiel.catalog.feature.settings.presentation.settings.SettingsIntent
import dev.exequiel.catalog.feature.settings.presentation.settings.SettingsState
import dev.exequiel.catalog.feature.settings.presentation.settings.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel con el menú. */
@Composable
fun SettingsDrawerRoute(
    drawerState: DrawerState,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsDrawerSheet(state = state, drawerState = drawerState, onIntent = viewModel::onIntent)
}

/**
 * El menú lateral: idioma y modo claro u oscuro, cada uno como un grupo de
 * opciones del drawer de Material, con la elegida marcada. Recibe el
 * [drawerState] para cerrarse con el gesto de volver predictivo.
 */
@Composable
fun SettingsDrawerSheet(
    state: SettingsState,
    drawerState: DrawerState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(drawerState = drawerState, modifier = modifier) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics { heading() },
            )
            SectionTitle(R.string.settings_language)
            LanguageOption.entries.forEach { option ->
                OptionItem(
                    label = option.label(),
                    icon = option.icon,
                    selected = state.language == option.language,
                    onClick = { onIntent(SettingsIntent.LanguageSelected(option.language)) },
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            SectionTitle(R.string.settings_theme)
            ThemeOption.entries.forEach { option ->
                OptionItem(
                    label = stringResource(option.label),
                    icon = option.icon,
                    selected = state.themeMode == option.themeMode,
                    onClick = { onIntent(SettingsIntent.ThemeModeSelected(option.themeMode)) },
                )
            }
            state.error?.let { error ->
                Text(
                    text = stringResource(error.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/** Título de un grupo de opciones, como pide Material para secciones del drawer. */
@Composable
private fun SectionTitle(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { heading() },
    )
}

/** Una opción del grupo. TalkBack la anuncia como botón de opción, marcado o no. */
@Composable
private fun OptionItem(label: String, @DrawableRes icon: Int, selected: Boolean, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = { Icon(painterResource(icon), contentDescription = null) },
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .semantics { role = Role.RadioButton },
    )
}

private enum class LanguageOption(val language: AppLanguageModel, @DrawableRes val icon: Int) {
    SYSTEM(AppLanguageModel.SYSTEM, R.drawable.ic_smartphone),
    SPANISH(AppLanguageModel.SPANISH, R.drawable.ic_language),
    ENGLISH(AppLanguageModel.ENGLISH, R.drawable.ic_language),
}

/** Cada idioma se nombra en su propio idioma, para encontrarlo aunque no se entienda el actual. */
@Composable
private fun LanguageOption.label(): String = stringResource(
    when (this) {
        LanguageOption.SYSTEM -> R.string.settings_follow_system
        LanguageOption.SPANISH -> R.string.language_spanish
        LanguageOption.ENGLISH -> R.string.language_english
    },
)

private enum class ThemeOption(val themeMode: ThemeModeModel, @StringRes val label: Int, @DrawableRes val icon: Int) {
    SYSTEM(ThemeModeModel.SYSTEM, R.string.settings_follow_system, R.drawable.ic_smartphone),
    LIGHT(ThemeModeModel.LIGHT, R.string.settings_theme_light, R.drawable.ic_light_mode),
    DARK(ThemeModeModel.DARK, R.string.settings_theme_dark, R.drawable.ic_dark_mode),
}

@Preview
@Composable
private fun SettingsDrawerSheetPreview() {
    CatalogTheme {
        SettingsDrawerSheet(
            state = SettingsState(language = AppLanguageModel.SPANISH, themeMode = ThemeModeModel.DARK),
            drawerState = rememberDrawerState(DrawerValue.Open),
            onIntent = {},
        )
    }
}
