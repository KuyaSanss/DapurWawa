package com.gavin.dapurwawa.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gavin.dapurwawa.ui.detail.RecipeDetailScreen
import com.gavin.dapurwawa.ui.discover.DiscoverScreen
import kotlinx.serialization.Serializable

@Serializable
object DiscoverRoute

@Serializable
data class RecipeDetailRoute(val id: String)

@Composable
fun DapurWawaNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = DiscoverRoute) {
        composable<DiscoverRoute> {
            DiscoverScreen(
                onRecipeClick = { id -> navController.navigate(RecipeDetailRoute(id)) },
            )
        }
        composable<RecipeDetailRoute> {
            RecipeDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
