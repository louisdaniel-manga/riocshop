package com.example.riocshop.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int
) {
    val lineTotal: Double get() = price * quantity
}

data class Cart(val items: List<CartItem>) {
    val total: Double get() = items.sumOf { it.lineTotal }
    val itemCount: Int get() = items.sumOf { it.quantity }
    val isEmpty: Boolean get() = items.isEmpty()
}

enum class AddToCartResult { ADDED, LOGIN_REQUIRED }