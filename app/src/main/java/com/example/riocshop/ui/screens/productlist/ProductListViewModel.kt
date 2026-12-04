package com.example.riocshop.ui.screens.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.toSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.repository.ProductRepository
import com.example.riocshop.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val repository: ProductRepository,
    favoritesRepository: FavoritesRepository,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        _uiState.value = ProductListUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getProducts()) {
                is DataResult.Success -> ProductListUiState.Success(result.data)
                is DataResult.Failure -> ProductListUiState.Error(result.error)
            }
        }
    }

    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onFavoriteClick(product: Product) {
        viewModelScope.launch { toggleFavorite(product.toSummary()) }
    }
}