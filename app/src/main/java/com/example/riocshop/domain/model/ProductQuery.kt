package com.example.riocshop.domain.model

data class ProductQuery(
    val search: String = "",
    val category: String? = null,
    val sort: SortOption = SortOption.DEFAULT,
    val limit: Int = 30,
    val skip: Int = 0
)