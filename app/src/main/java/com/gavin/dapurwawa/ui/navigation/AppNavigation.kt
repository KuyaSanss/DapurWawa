package com.gavin.dapurwawa.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.repository.RecipeRepository
import com.gavin.dapurwawa.data.repository.Session
import com.gavin.dapurwawa.ui.auth.LoginScreen
import com.gavin.dapurwawa.ui.account.AccountScreen
import com.gavin.dapurwawa.ui.detail.RecipeDetailScreen
import com.gavin.dapurwawa.ui.discover.DiscoverScreen
import com.gavin.dapurwawa.ui.placeholder.PlaceholderTabScreen
import com.gavin.dapurwawa.ui.theme.DapurColors
import com.gavin.dapurwawa.ui.upload.UploadRecipeScreen
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable
data object HomeRoute

@Serializable
data object DiscoverRoute

@Serializable
data object AccountRoute

@Serializable
data class RecipeDetailRoute(val recipeId: String)

@Serializable
data class UploadRecipeRoute(val editId: String? = null)

/** startWithSignUp: buka langsung form daftar. fromGuest: dibuka dari mode guest, jadi tombol guest disembunyikan. */
@Serializable
data class LoginRoute(val startWithSignUp: Boolean = false, val fromGuest: Boolean = false)

private data class BottomTab(val route: Any, val routeClass: KClass<*>, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(HomeRoute, HomeRoute::class, "Home", Icons.Rounded.Home),
    BottomTab(DiscoverRoute, DiscoverRoute::class, "Discover", Icons.Rounded.Search),
    BottomTab(AccountRoute, AccountRoute::class, "Account", Icons.Rounded.Person),
)

/**
 * Gerbang login: kalau belum login tampilkan halaman Login,
 * kalau sudah login / guest tampilkan aplikasi. Saat sign out otomatis kembali ke Login.
 */
@Composable
fun DapurWawaNavHost() {
    val app = LocalContext.current.applicationContext as DapurWawaApp
    val session by app.container.authRepository.session.collectAsStateWithLifecycle()
    if (session == Session.SignedOut) {
        LoginScreen(onSignedIn = {}, onGuest = {})
    } else {
        DapurWawaAppContent()
    }
}

@Composable
private fun DapurWawaAppContent() {
    val startDestination: Any = HomeRoute
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab -> destination?.hasRoute(tab.routeClass) == true }

    Scaffold(
        containerColor = DapurColors.Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    bottomTabs.forEach { tab ->
                        val selected = destination?.hasRoute(tab.routeClass) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.switchTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = DapurColors.PrimarySoft,
                                selectedIconColor = DapurColors.Primary,
                                selectedTextColor = DapurColors.TextPrimary,
                                unselectedIconColor = DapurColors.TextSecondary,
                                unselectedTextColor = DapurColors.TextSecondary,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else androidx.compose.ui.unit.Dp(0f)),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
            ) {
                composable<HomeRoute> {
                    PlaceholderTabScreen(
                        title = "Home",
                        owner = "Rafi",
                        description = "Ide Hari Ini, Resep Hemat, Masak Cepat, dan Terakhir Dilihat.",
                        onOpenRandomRecipe = { navController.navigate(RecipeDetailRoute(RecipeRepository.RANDOM_ID)) },
                    )
                }
                composable<DiscoverRoute> {
                    DiscoverScreen(
                        onRecipeClick = { id -> navController.navigate(RecipeDetailRoute(id)) },
                    )
                }
                composable<AccountRoute> {
                    AccountScreen(
                        onRecipeClick = { navController.navigate(RecipeDetailRoute(it)) },
                        onUploadClick = { navController.navigate(UploadRecipeRoute()) },
                        onEditRecipe = { navController.navigate(UploadRecipeRoute(editId = it)) },
                        onExploreClick = { navController.switchTab(DiscoverRoute) },
                        onSignIn = { navController.navigate(LoginRoute(fromGuest = true)) },
                        onSignedOut = {}, // gerbang login di DapurWawaNavHost otomatis menampilkan Login
                    )
                }
                composable<LoginRoute>(
                    enterTransition = { slideInHorizontally { it } },
                    popExitTransition = { slideOutHorizontally { it } },
                ) {
                    // Dibuka dari mode guest: setelah berhasil login, kembali ke halaman sebelumnya
                    LoginScreen(
                        onSignedIn = { navController.navigateUp() },
                        onGuest = { navController.navigateUp() },
                        showGuestOption = false,
                    )
                }
                composable<RecipeDetailRoute>(
                    enterTransition = { slideInHorizontally { it } },
                    popExitTransition = { slideOutHorizontally { it } },
                ) {
                    RecipeDetailScreen(
                        onBack = { navController.navigateUp() },
                        onSignIn = { navController.navigate(LoginRoute(fromGuest = true)) },
                    )
                }
                composable<UploadRecipeRoute>(
                    enterTransition = { slideInHorizontally { it } },
                    popExitTransition = { slideOutHorizontally { it } },
                ) {
                    UploadRecipeScreen(
                        onBack = { navController.navigateUp() },
                        onSaved = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

private fun NavHostController.switchTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
