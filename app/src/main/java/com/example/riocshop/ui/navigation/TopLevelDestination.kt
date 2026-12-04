package com.example.riocshop.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.riocshop.R

enum class TopLevelDestination(
    val route: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    HOME(ProductList, R.string.nav_home, Icons.Filled.Home),
    FAVORITES(Favorites, R.string.nav_favorites, Icons.Filled.Favorite),
    CART(CartRoute, R.string.nav_cart, Icons.Filled.ShoppingCart),
    PROFILE(Profile, R.string.nav_profile, Icons.Filled.Person)
}