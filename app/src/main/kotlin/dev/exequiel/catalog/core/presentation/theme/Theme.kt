package dev.exequiel.catalog.core.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import dev.exequiel.catalog.R

/**
 * El tema de la app. Los colores salen de `res/values/colors.xml` y de su
 * variante `values-night`: el sistema elige la paleta según el modo, y ninguna
 * pantalla define un color propio. No se usa el color dinámico (Material You):
 * la app tiene la paleta de Conexa en los dos modos.
 */
@Composable
fun CatalogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) appDarkColorScheme() else appLightColorScheme(),
        typography = Typography,
        content = content,
    )
}

/** El fondo de las fotos de producto: van sobre blanco en los dos modos. */
val ColorScheme.productImageBackground: Color
    @Composable
    @ReadOnlyComposable
    get() = colorResource(R.color.product_image_background)

// Las dos funciones leen los mismos recursos; values-night da la versión oscura.
// Elegir light o dark sólo cambia los valores por defecto de Material para roles
// que no estén en la paleta.

@Composable
@ReadOnlyComposable
private fun appLightColorScheme() = lightColorScheme(
    primary = colorResource(R.color.md_primary),
    onPrimary = colorResource(R.color.md_on_primary),
    primaryContainer = colorResource(R.color.md_primary_container),
    onPrimaryContainer = colorResource(R.color.md_on_primary_container),
    inversePrimary = colorResource(R.color.md_inverse_primary),
    secondary = colorResource(R.color.md_secondary),
    onSecondary = colorResource(R.color.md_on_secondary),
    secondaryContainer = colorResource(R.color.md_secondary_container),
    onSecondaryContainer = colorResource(R.color.md_on_secondary_container),
    tertiary = colorResource(R.color.md_tertiary),
    onTertiary = colorResource(R.color.md_on_tertiary),
    tertiaryContainer = colorResource(R.color.md_tertiary_container),
    onTertiaryContainer = colorResource(R.color.md_on_tertiary_container),
    background = colorResource(R.color.md_background),
    onBackground = colorResource(R.color.md_on_background),
    surface = colorResource(R.color.md_surface),
    onSurface = colorResource(R.color.md_on_surface),
    surfaceVariant = colorResource(R.color.md_surface_variant),
    onSurfaceVariant = colorResource(R.color.md_on_surface_variant),
    surfaceTint = colorResource(R.color.md_primary),
    inverseSurface = colorResource(R.color.md_inverse_surface),
    inverseOnSurface = colorResource(R.color.md_inverse_on_surface),
    error = colorResource(R.color.md_error),
    onError = colorResource(R.color.md_on_error),
    errorContainer = colorResource(R.color.md_error_container),
    onErrorContainer = colorResource(R.color.md_on_error_container),
    outline = colorResource(R.color.md_outline),
    outlineVariant = colorResource(R.color.md_outline_variant),
    scrim = colorResource(R.color.md_scrim),
    surfaceBright = colorResource(R.color.md_surface_bright),
    surfaceDim = colorResource(R.color.md_surface_dim),
    surfaceContainerLowest = colorResource(R.color.md_surface_container_lowest),
    surfaceContainerLow = colorResource(R.color.md_surface_container_low),
    surfaceContainer = colorResource(R.color.md_surface_container),
    surfaceContainerHigh = colorResource(R.color.md_surface_container_high),
    surfaceContainerHighest = colorResource(R.color.md_surface_container_highest),
)

@Composable
@ReadOnlyComposable
private fun appDarkColorScheme() = darkColorScheme(
    primary = colorResource(R.color.md_primary),
    onPrimary = colorResource(R.color.md_on_primary),
    primaryContainer = colorResource(R.color.md_primary_container),
    onPrimaryContainer = colorResource(R.color.md_on_primary_container),
    inversePrimary = colorResource(R.color.md_inverse_primary),
    secondary = colorResource(R.color.md_secondary),
    onSecondary = colorResource(R.color.md_on_secondary),
    secondaryContainer = colorResource(R.color.md_secondary_container),
    onSecondaryContainer = colorResource(R.color.md_on_secondary_container),
    tertiary = colorResource(R.color.md_tertiary),
    onTertiary = colorResource(R.color.md_on_tertiary),
    tertiaryContainer = colorResource(R.color.md_tertiary_container),
    onTertiaryContainer = colorResource(R.color.md_on_tertiary_container),
    background = colorResource(R.color.md_background),
    onBackground = colorResource(R.color.md_on_background),
    surface = colorResource(R.color.md_surface),
    onSurface = colorResource(R.color.md_on_surface),
    surfaceVariant = colorResource(R.color.md_surface_variant),
    onSurfaceVariant = colorResource(R.color.md_on_surface_variant),
    surfaceTint = colorResource(R.color.md_primary),
    inverseSurface = colorResource(R.color.md_inverse_surface),
    inverseOnSurface = colorResource(R.color.md_inverse_on_surface),
    error = colorResource(R.color.md_error),
    onError = colorResource(R.color.md_on_error),
    errorContainer = colorResource(R.color.md_error_container),
    onErrorContainer = colorResource(R.color.md_on_error_container),
    outline = colorResource(R.color.md_outline),
    outlineVariant = colorResource(R.color.md_outline_variant),
    scrim = colorResource(R.color.md_scrim),
    surfaceBright = colorResource(R.color.md_surface_bright),
    surfaceDim = colorResource(R.color.md_surface_dim),
    surfaceContainerLowest = colorResource(R.color.md_surface_container_lowest),
    surfaceContainerLow = colorResource(R.color.md_surface_container_low),
    surfaceContainer = colorResource(R.color.md_surface_container),
    surfaceContainerHigh = colorResource(R.color.md_surface_container_high),
    surfaceContainerHighest = colorResource(R.color.md_surface_container_highest),
)
