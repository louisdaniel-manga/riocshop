package com.example.riocshop.ui.screens.productdetail

import com.example.riocshop.domain.model.AppError
import com.example.riocshop.domain.model.Product

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: Product) : ProductDetailUiState
    data class Error(val error: AppError) : ProductDetailUiState
}