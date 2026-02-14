package com.masteren.myapplication.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.masteren.myapplication.ui.screen.DemoScreen
import com.masteren.myapplication.ui.screen.LoginScreen
import com.masteren.myapplication.ui.screen.PantryScreen
import com.masteren.myapplication.viewmodel.AuthViewModel
import com.masteren.myapplication.viewmodel.DemoViewModel
import com.masteren.myapplication.viewmodel.PantryViewModel

sealed class AppRoute(val route: String, val title: String) {
    data object Login : AppRoute("login", "ログイン")
    data object Demo : AppRoute("demo", "デモ")
    data object Pantry : AppRoute("pantry", "在庫")
}

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    pantryViewModel: PantryViewModel,
    demoViewModel: DemoViewModel
) {
    val navController = rememberNavController()
    val startRoute = if (authViewModel.hasSession()) AppRoute.Demo.route else AppRoute.Login.route
    val tabs = listOf(AppRoute.Demo, AppRoute.Pantry)

    NavHost(navController = navController, startDestination = startRoute) {
        composable(AppRoute.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoute.Demo.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Demo.route) {
            MainScaffold(navController = navController, tabs = tabs) { modifier ->
                DemoScreen(
                    modifier = modifier,
                    authViewModel = authViewModel,
                    demoViewModel = demoViewModel,
                    onUnauthorized = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(AppRoute.Pantry.route) {
            MainScaffold(navController = navController, tabs = tabs) { modifier ->
                PantryScreen(
                    modifier = modifier,
                    pantryViewModel = pantryViewModel,
                    authViewModel = authViewModel,
                    onUnauthorized = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MainScaffold(
    navController: androidx.navigation.NavHostController,
    tabs: List<AppRoute>,
    content: @Composable (Modifier) -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(tab.title) },
                        icon = {}
                    )
                }
            }
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}
