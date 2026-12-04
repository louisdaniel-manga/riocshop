package com.example.riocshop.data.local

import androidx.room.Entity

@Entity(tableName = "cart_items", primaryKeys = ["userId", "productId"])
data class CartItemEntity(
    val userId: Int,
    val productId: Int,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int,
    val addedAt: Long
)