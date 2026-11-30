package com.example.riocshop.ui.screens.productlist

import com.example.riocshop.domain.model.AppError
import com.example.riocshop.domain.model.Product

sealed interface ProductListUiState {
    data object Loading : ProductListUiState
    data class Success(val products: List<Product>) : ProductListUiState
    data class Error(val error: AppError) : ProductListUiState
}