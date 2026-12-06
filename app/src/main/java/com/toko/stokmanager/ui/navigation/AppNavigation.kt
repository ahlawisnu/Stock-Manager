package com.toko.stokmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.toko.stokmanager.ui.screens.AddProductScreen
import com.toko.stokmanager.ui.screens.CreateOrderScreen
import com.toko.stokmanager.ui.screens.HomeScreen
import com.toko.stokmanager.ui.screens.OrderHistoryScreen
import com.toko.stokmanager.ui.screens.ProductListScreen
import com.toko.stokmanager.ui.screens.SettingsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddProduct : Screen("add_product")
    object ProductList : Screen("product_list")
    object CreateOrder : Screen("create_order")
    object OrderHistory : Screen("order_history")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToAddProduct = { navController.navigate(Screen.AddProduct.route) },
                onNavigateToProductList = { navController.navigate(Screen.ProductList.route) },
                onNavigateToCreateOrder = { navController.navigate(Screen.CreateOrder.route) },
                onNavigateToOrderHistory = { navController.navigate(Screen.OrderHistory.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.AddProduct.route) {
            AddProductScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.ProductList.route) {
            ProductListScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.CreateOrder.route) {
            CreateOrderScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.OrderHistory.route) {
            OrderHistoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}