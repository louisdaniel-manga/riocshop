package com.example.riocshop.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ProductList

@Serializable
data class ProductDetail(val productId: Int)

@Serializable
data object Favorites

@Serializable
data object Login

@Serializable
data object Profile

@Serializable
data object CartRoute