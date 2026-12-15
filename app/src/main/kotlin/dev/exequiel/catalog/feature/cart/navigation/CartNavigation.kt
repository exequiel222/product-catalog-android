package dev.exequiel.catalog.feature.cart.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.exequiel.catalog.feature.cart.presentation.ui.cart.CartRoute
import kotlinx.serialization.Serializable

@Serializable
data object CartDestination

/** A dónde puede ir esta feature. La implementa la app. */
interface CartRouter {
    fun goBack()
}

fun NavGraphBuilder.cartDestinations(router: CartRouter) {
    composable<CartDestination> { CartRoute(router) }
}
