package dev.exequiel.catalog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.exequiel.catalog.feature.cart.navigation.cartDestinations
import dev.exequiel.catalog.feature.catalog.navigation.CatalogDestination
import dev.exequiel.catalog.feature.catalog.navigation.catalogDestinations

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val router = remember(navController) { AppRouter(navController) }
    NavHost(navController = navController, startDestination = CatalogDestination) {
        catalogDestinations(router)
        cartDestinations(router)
    }
}
