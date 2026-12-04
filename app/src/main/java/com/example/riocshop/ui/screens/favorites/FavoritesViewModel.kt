package com.example.riocshop.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.riocshop.domain.model.ProductSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface FavoritesUiState {
    data object Loading: FavoritesUiState
    data class Content(val favorites: List<ProductSummary>) : FavoritesUiState
}

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    favoritesRepository: FavoritesRepository,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {
    val uiState: StateFlow<FavoritesUiState> = favoritesRepository.observeFavorites()
        .map<List<ProductSummary>, FavoritesUiState> { FavoritesUiState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState.Loading)

    fun onFavoriteClick(product: ProductSummary) {
        viewModelScope.launch { toggleFavorite(product) }
    }
}