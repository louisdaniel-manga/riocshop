package com.example.riocshop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.riocshop.ui.screens.cart.CartScreen
import com.example.riocshop.ui.screens.favorites.FavoritesScreen
import com.example.riocshop.ui.screens.login.LoginScreen
import com.example.riocshop.ui.screens.productdetail.ProductDetailScreen
import com.example.riocshop.ui.screens.productlist.ProductListScreen
import com.example.riocshop.ui.screens.profile.ProfileScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = ProductList,
        modifier = modifier
    ) {
        composable<ProductList> {
            ProductListScreen(
                onProductClick = { id -> navController.navigate(ProductDetail(id)) }
            )
        }
        composable<Favorites> {
            FavoritesScreen(onProductClick = {navController.navigate(ProductDetail(it))})
        }
        composable<Profile> {
            ProfileScreen(onLoginClick = { navController.navigate(Login) })
        }
        composable<Login> {
            LoginScreen(
                onLoggedIn = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable<ProductDetail> {
            ProductDetailScreen(
                onBack = { navController.popBackStack() },
                onLoginRequired = { navController.navigate(Login) },
                onOpenCart = { navController.navigateToTopLevel(CartRoute) }
            )
        }
        composable<CartRoute> {
            CartScreen(
                onLoginClick = { navController.navigate(Login) },
                onProductClick = { navController.navigate(ProductDetail(it)) }
            )
        }
    }
}