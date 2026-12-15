package dev.exequiel.catalog.feature.productdetail.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.exequiel.catalog.feature.productdetail.presentation.ui.productdetail.ProductDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailDestination(val productId: Int)

/** A dónde puede ir esta feature. La implementa la app. */
interface ProductDetailRouter {
    fun openCart()

    fun goBack()
}

fun NavGraphBuilder.productDetailDestinations(router: ProductDetailRouter) {
    composable<ProductDetailDestination> { ProductDetailRoute(router) }
}
