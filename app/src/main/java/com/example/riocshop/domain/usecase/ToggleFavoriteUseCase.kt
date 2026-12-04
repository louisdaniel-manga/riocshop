package com.example.riocshop.domain.usecase

import com.example.riocshop.domain.model.ProductSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(product: ProductSummary) {
        if (repository.isFavorite(product.id)) repository.remove(product.id)
        else repository.add(product)
    }
}