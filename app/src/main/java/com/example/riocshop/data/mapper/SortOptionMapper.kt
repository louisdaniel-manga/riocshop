package com.example.riocshop.data.mapper

import com.example.riocshop.domain.model.SortOption

internal fun SortOption.toApiParams(): Pair<String?, String?> = when (this) {
    SortOption.DEFAULT -> null to null
    SortOption.PRICE_ASC -> "price" to "asc"
    SortOption.PRICE_DESC -> "price" to "desc"
    SortOption.RATING_DESC -> "rating" to "desc"
    SortOption.TITLE_ASC -> "title" to "asc"
}