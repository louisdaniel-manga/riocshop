package com.example.riocshop.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val thumbnail: String,
    val images: List<String>,
    val reviews: List<Review>
)

data class Review(
    val rating: Int,
    val comment: String,
    val date: String,
    val reviewerName: String
)