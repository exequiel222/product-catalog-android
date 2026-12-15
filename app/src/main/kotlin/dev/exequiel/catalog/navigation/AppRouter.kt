package dev.exequiel.catalog.navigation

import androidx.navigation.NavHostController
import dev.exequiel.catalog.feature.cart.navigation.CartDestination
import dev.exequiel.catalog.feature.cart.navigation.CartRouter
import dev.exequiel.catalog.feature.catalog.navigation.CatalogDestination
import dev.exequiel.catalog.feature.catalog.navigation.CatalogRouter
import dev.exequiel.catalog.feature.productdetail.navigation.ProductDetailDestination
import dev.exequiel.catalog.feature.productdetail.navigation.ProductDetailRouter
import dev.exequiel.catalog.feature.splash.navigation.SplashDestination
import dev.exequiel.catalog.feature.splash.navigation.SplashRouter

/**
 * El único que conoce todos los destinos: implementa el router de cada feature.
 * Cuando se sume una feature, se agrega su interfaz acá.
 */
class AppRouter(
    private val navController: NavHostController,
    private val onOpenMenu: () -> Unit,
) : SplashRouter, CatalogRouter, ProductDetailRouter, CartRouter {

    override fun openCatalog() {
        navController.navigate(CatalogDestination) {
            popUpTo<SplashDestination> { inclusive = true }
        }
    }

    // launchSingleTop: un doble toque no apila dos veces la misma pantalla.
    override fun openProductDetail(productId: Int) {
        navController.navigate(ProductDetailDestination(productId)) { launchSingleTop = true }
    }

    override fun openCart() {
        navController.navigate(CartDestination) { launchSingleTop = true }
    }

    /** El menú no es un destino: es el drawer que envuelve al NavHost. */
    override fun openMenu() = onOpenMenu()

    /** Nunca saca la última pantalla: un NavHost vacío deja la app en blanco. */
    override fun goBack() {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }
}
