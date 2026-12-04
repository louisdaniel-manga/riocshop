package com.example.riocshop.data.repository

import com.example.riocshop.data.local.FavoriteDao
import com.example.riocshop.data.mapper.toDomain
import com.example.riocshop.data.mapper.toEntity
import com.example.riocshop.domain.model.ProductSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<ProductSummary>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        dao.observeIds().map { it.toSet() }

    override suspend fun isFavorite(productId: Int) = dao.exists(productId)

    override suspend fun add(product: ProductSummary) =
        dao.insert(product.toEntity(System.currentTimeMillis()))

    override suspend fun remove(productId: Int) = dao.deleteById(productId)
}