package dev.exequiel.catalog.feature.catalog.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.exequiel.catalog.feature.catalog.presentation.ui.catalog.CatalogRoute
import dev.exequiel.catalog.feature.catalog.presentation.ui.productdetail.ProductDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data object CatalogDestination

@Serializable
data class ProductDetailDestination(val productId: Int)

/**
 * A dónde puede ir esta feature. La implementa la app: la feature no conoce las
 * pantallas de las otras.
 */
interface CatalogRouter {
    fun openProductDetail(productId: Int)

    fun openCart()

    fun goBack()
}

fun NavGraphBuilder.catalogDestinations(router: CatalogRouter) {
    composable<CatalogDestination> { CatalogRoute(router) }
    composable<ProductDetailDestination> { ProductDetailRoute(router) }
}
