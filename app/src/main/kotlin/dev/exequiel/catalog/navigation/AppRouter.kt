package dev.exequiel.catalog.navigation

import androidx.navigation.NavHostController
import dev.exequiel.catalog.feature.catalog.navigation.CatalogRouter
import dev.exequiel.catalog.feature.catalog.navigation.ProductDetailDestination

/**
 * El único que conoce todos los destinos: implementa el router de cada feature.
 * Cuando se sume una feature, se agrega su interfaz acá.
 */
class AppRouter(private val navController: NavHostController) : CatalogRouter {

    override fun openProductDetail(productId: Int) {
        // launchSingleTop: un doble toque no apila dos veces el mismo detalle.
        navController.navigate(ProductDetailDestination(productId)) { launchSingleTop = true }
    }

    /** Nunca saca la última pantalla: un NavHost vacío deja la app en blanco. */
    override fun goBack() {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }
}
