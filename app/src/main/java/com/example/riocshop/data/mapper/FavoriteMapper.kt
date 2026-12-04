package com.example.riocshop.data.mapper

import com.example.riocshop.data.local.FavoriteEntity
import com.example.riocshop.domain.model.ProductSummary


fun FavoriteEntity.toDomain() = ProductSummary(id, title, price, rating, thumbnail)

fun ProductSummary.toEntity(addedAt: Long) = FavoriteEntity(id, title, price, rating, thumbnail, addedAt)