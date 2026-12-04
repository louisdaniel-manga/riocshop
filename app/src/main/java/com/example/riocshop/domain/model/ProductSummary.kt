package com.example.riocshop.domain.model

data class ProductSummary(
    val id: Int,
    val title: String,
    val price: Double,
    val rating: Double,
    val thumbnail: String
)

fun Product.toSummary() = ProductSummary(id, title, price, rating, thumbnail)