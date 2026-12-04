package com.example.riocshop.ui.screens.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.riocshop.domain.model.AddToCartResult
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.toSummary
import com.example.riocshop.domain.repository.AuthRepository
import com.example.riocshop.domain.repository.CartRepository
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.repository.ProductRepository
import com.example.riocshop.domain.usecase.ToggleFavoriteUseCase
import com.example.riocshop.ui.navigation.ProductDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProductDetailEvent {
    data object AddedToCart : ProductDetailEvent
    data object LoginRequired : ProductDetailEvent
}
@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
    favoritesRepository: FavoritesRepository,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val cartRepository: CartRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val productId: Int = savedStateHandle.toRoute<ProductDetail>().productId

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = favoritesRepository.observeFavoriteIds()
        .map { productId in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _events = Channel<ProductDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Vrai quand un invité a demandé l'ajout et a été envoyé vers l'écran de login
    private var pendingAddToCart = false

    init {
        loadProduct()
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                if (user != null && pendingAddToCart) {
                    pendingAddToCart = false
                    addToCart()
                }
            }
        }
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

    fun onFavoriteClick() {
        val product = (_uiState.value as? ProductDetailUiState.Success)?.product ?: return
        viewModelScope.launch { toggleFavorite(product.toSummary()) }
    }

    fun onAddToCartClick() {
        viewModelScope.launch { addToCart() }
    }

    private suspend fun addToCart() {
        val product = (_uiState.value as? ProductDetailUiState.Success)?.product ?: return
        when (cartRepository.addItem(product.toSummary())) {
            AddToCartResult.ADDED -> _events.send(ProductDetailEvent.AddedToCart)
            AddToCartResult.LOGIN_REQUIRED -> {
                pendingAddToCart = true
                _events.send(ProductDetailEvent.LoginRequired)
            }
        }
    }
}