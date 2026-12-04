package com.example.riocshop.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.riocshop.domain.model.Cart
import com.example.riocshop.domain.model.CartItem
import com.example.riocshop.domain.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CartUiState {
    data object Loading : CartUiState
    data object Guest : CartUiState
    data class Content(val cart: Cart) : CartUiState
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = cartRepository.observeCart()
        .map<Cart?, CartUiState> { cart ->
            if (cart == null) CartUiState.Guest else CartUiState.Content(cart)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState.Loading)

    fun onQuantityChange(item: CartItem, quantity: Int) {
        viewModelScope.launch { cartRepository.updateQuantity(item.productId, quantity) }
    }

    fun onRemove(item: CartItem) {
        viewModelScope.launch { cartRepository.removeItem(item.productId) }
    }

    fun onClear() {
        viewModelScope.launch { cartRepository.clear() }
    }
}