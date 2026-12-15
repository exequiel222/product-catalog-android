package dev.exequiel.catalog.feature.splash.presentation.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import dev.exequiel.catalog.feature.splash.navigation.SplashRouter
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val PresentationDuration = 1500.milliseconds

/**
 * Muestra la presentación y sigue al catálogo. No tiene ViewModel: no hay estado
 * ni acciones del usuario, sólo una espera.
 */
@Composable
fun SplashRoute(router: SplashRouter) {
    val currentRouter by rememberUpdatedState(router)
    LaunchedEffect(Unit) {
        delay(PresentationDuration)
        currentRouter.openCatalog()
    }

    SplashScreen()
}
