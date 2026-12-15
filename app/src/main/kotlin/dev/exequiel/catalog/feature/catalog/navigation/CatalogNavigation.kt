package dev.exequiel.catalog.feature.catalog.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.CatalogRoute
import kotlinx.serialization.Serializable

@Serializable
data object CatalogDestination

/**
 * A dónde puede ir esta feature. La implementa la app: la feature no conoce las
 * pantallas de las otras.
 */
interface CatalogRouter {
    fun openProductDetail(productId: Int)

    fun openCart()

    /** El menú lateral con el idioma y el modo claro u oscuro. */
    fun openMenu()
}

fun NavGraphBuilder.catalogDestinations(router: CatalogRouter) {
    composable<CatalogDestination> { CatalogRoute(router) }
}
