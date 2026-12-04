package com.example.riocshop.data.mapper

import com.example.riocshop.data.local.CartItemEntity
import com.example.riocshop.domain.model.CartItem
import com.example.riocshop.domain.model.ProductSummary

fun CartItemEntity.toDomain() = CartItem(productId, title, price, thumbnail, quantity)

fun ProductSummary.toCartEntity(userId: Int, addedAt: Long) = CartItemEntity(
    userId = userId,
    productId = id,
    title = title,
    price = price,
    thumbnail = thumbnail,
    quantity = 1,
    addedAt = addedAt
)