package dev.exequiel.catalog.core.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

private val Default = Typography()

/**
 * La escala tipográfica de Material, con los títulos en semibold: marcan la
 * jerarquía (barra superior, precios, totales) sin cambiar de fuente.
 */
internal val Typography = Typography(
    headlineSmall = Default.headlineSmall.copy(fontWeight = FontWeight.Medium),
    headlineMedium = Default.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Default.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Default.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)
