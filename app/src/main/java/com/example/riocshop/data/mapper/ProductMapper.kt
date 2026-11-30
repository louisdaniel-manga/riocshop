package com.example.riocshop.data.mapper

import com.example.riocshop.data.remote.dto.ProductDto
import com.example.riocshop.data.remote.dto.ReviewDto
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.Review

fun ProductDto.toDomain() = Product(
    id = id,
    title = title,
    description = description,
    category = category,
    price = price,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    thumbnail = thumbnail,
    images = images,
    reviews = reviews.map { it.toDomain() }
)

fun ReviewDto.toDomain() = Review(rating, comment, date, reviewerName)