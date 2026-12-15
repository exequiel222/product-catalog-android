package dev.exequiel.catalog.feature.splash.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.exequiel.catalog.feature.splash.presentation.ui.splash.SplashRoute
import kotlinx.serialization.Serializable

@Serializable
data object SplashDestination

/** A dónde puede ir esta feature. La implementa la app. */
interface SplashRouter {
    /** Sale de la presentación: «Volver» desde el catálogo cierra la app, no vuelve acá. */
    fun openCatalog()
}

fun NavGraphBuilder.splashDestinations(router: SplashRouter) {
    composable<SplashDestination> { SplashRoute(router) }
}
