package com.example.riocshop.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
    val addedAt: Long
)