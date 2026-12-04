package com.example.riocshop.domain.repository


import com.example.riocshop.domain.model.ProductSummary
import kotlinx.coroutines.flow.Flow

interface  FavoritesRepository {
    fun observeFavorites(): Flow<List<ProductSummary>>
    fun observeFavoriteIds(): Flow<Set<Int>>
    suspend fun isFavorite(productId: Int): Boolean
    suspend fun add(product: ProductSummary)
    suspend fun remove(productId: Int)
}