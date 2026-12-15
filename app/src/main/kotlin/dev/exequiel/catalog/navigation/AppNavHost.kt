package dev.exequiel.catalog.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.exequiel.catalog.feature.cart.navigation.cartDestinations
import dev.exequiel.catalog.feature.catalog.navigation.catalogDestinations
import dev.exequiel.catalog.feature.productdetail.navigation.productDetailDestinations
import dev.exequiel.catalog.feature.splash.navigation.SplashDestination
import dev.exequiel.catalog.feature.splash.navigation.splashDestinations

/*
 * Fade sin superposición: la pantalla que se va se desvanece del todo y recién
 * después aparece la nueva. Es la misma al entrar y al volver, también con el
 * gesto de volver predictivo, así salir de una pantalla es la inversa exacta de
 * entrar. El fundido cruzado por defecto encimaba las dos pantallas al volver
 * (la que se iba ya tenía contenido) y se veía sucio. Dura 700 ms en total, como
 * el de Navigation.
 */
private const val FADE_OUT_MILLIS = 300
private const val FADE_IN_MILLIS = 400

private val ScreenEnter: EnterTransition = fadeIn(tween(durationMillis = FADE_IN_MILLIS, delayMillis = FADE_OUT_MILLIS))
private val ScreenExit: ExitTransition = fadeOut(tween(durationMillis = FADE_OUT_MILLIS))

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val router = remember(navController) { AppRouter(navController) }
    NavHost(
        navController = navController,
        startDestination = SplashDestination,
        enterTransition = { ScreenEnter },
        exitTransition = { ScreenExit },
        popEnterTransition = { ScreenEnter },
        popExitTransition = { ScreenExit },
        predictivePopEnterTransition = { ScreenEnter },
        predictivePopExitTransition = { ScreenExit },
    ) {
        splashDestinations(router)
        catalogDestinations(router)
        productDetailDestinations(router)
        cartDestinations(router)
    }
}
