package com.example.riocshop.ui.screens.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.toSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.repository.ProductRepository
import com.example.riocshop.domain.usecase.ToggleFavoriteUseCase
import com.example.riocshop.ui.navigation.ProductDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
    favoritesRepository: FavoritesRepository,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val productId: Int = savedStateHandle.toRoute<ProductDetail>().productId

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun loadProduct() {
        _uiState.value = ProductDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getProduct(productId)) {
                is DataResult.Success -> ProductDetailUiState.Success(result.data)
                is DataResult.Failure -> ProductDetailUiState.Error(result.error)
            }
        }
    }

    val isFavorite: StateFlow<Boolean> = favoritesRepository.observeFavoriteIds()
        .map { productId in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun onFavoriteClick() {
        val product = (_uiState.value as? ProductDetailUiState.Success)?.product ?: return
        viewModelScope.launch { toggleFavorite(product.toSummary()) }
    }
}