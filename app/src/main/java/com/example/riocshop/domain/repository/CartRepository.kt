package com.example.riocshop.domain.repository

import com.example.riocshop.domain.model.AddToCartResult
import com.example.riocshop.domain.model.Cart
import com.example.riocshop.domain.model.ProductSummary
import kotlinx.coroutines.flow.Flow

/** Panier de l'utilisateur connecté. Pour un invité : null / LOGIN_REQUIRED / aucun effet. */
interface CartRepository {
    fun observeCart(): Flow<Cart?>
    fun observeItemCount(): Flow<Int>
    suspend fun addItem(product: ProductSummary): AddToCartResult
    suspend fun updateQuantity(productId: Int, quantity: Int)
    suspend fun removeItem(productId: Int)
    suspend fun clear()
}