package com.gavin.dapurwawa.views

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gavin.dapurwawa.navigation.AccountDestination
import com.gavin.dapurwawa.navigation.DiscoverDestination
import com.gavin.dapurwawa.navigation.HomeDestination
import com.gavin.dapurwawa.ui.theme.BackgroundLavender
import com.gavin.dapurwawa.ui.theme.CardWhite
import com.gavin.dapurwawa.ui.theme.NunitoFontFamily
import com.gavin.dapurwawa.ui.theme.PrimaryAccent
import com.gavin.dapurwawa.ui.theme.SurfaceLavenderLight
import com.gavin.dapurwawa.ui.theme.TextPrimary
import com.gavin.dapurwawa.ui.theme.TextSecondary
import com.gavin.dapurwawa.viewmodels.HomeViewModel

private data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any,
    val matchesRoute: (androidx.navigation.NavDestination?) -> Boolean
)

@Composable
fun DapurWawaApp(
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navItems = listOf(
        BottomNavItem(
            label = "Home",
            selectedIcon = Icons.Rounded.Home,
            unselectedIcon = Icons.Outlined.Home,
            route = HomeDestination,
            matchesRoute = { it?.hasRoute<HomeDestination>() == true }
        ),
        BottomNavItem(
            label = "Discover",
            selectedIcon = Icons.Rounded.Search,
            unselectedIcon = Icons.Rounded.Search,
            route = DiscoverDestination,
            matchesRoute = { it?.hasRoute<DiscoverDestination>() == true }
        ),
        BottomNavItem(
            label = "Akun",
            selectedIcon = Icons.Rounded.Person,
            unselectedIcon = Icons.Outlined.Person,
            route = AccountDestination,
            matchesRoute = { it?.hasRoute<AccountDestination>() == true }
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundLavender,
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = SurfaceLavenderLight.copy(alpha = 0.65f)
                )
                NavigationBar(
                    containerColor = CardWhite,
                    tonalElevation = 0.dp
                ) {
                    navItems.forEach { item ->
                        val selected = item.matchesRoute(currentDestination)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontFamily = NunitoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TextPrimary,
                                selectedTextColor = TextPrimary,
                                indicatorColor = PrimaryAccent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            composable<HomeDestination> {
                HomeView(viewModel = homeViewModel)
            }
            composable<DiscoverDestination> {
                DiscoverPlaceholderView()
            }
            composable<AccountDestination> {
                AccountPlaceholderView()
            }
        }
    }
}
