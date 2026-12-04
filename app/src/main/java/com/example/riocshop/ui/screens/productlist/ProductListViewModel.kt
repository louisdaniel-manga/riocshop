package com.example.riocshop.ui.screens.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.ProductQuery
import com.example.riocshop.domain.model.SortOption
import com.example.riocshop.domain.model.toSummary
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.repository.ProductRepository
import com.example.riocshop.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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

    private val _query = MutableStateFlow(ProductQuery())
    val query: StateFlow<ProductQuery> = _query.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var loadJob: Job? = null

    init {
        load()
        loadCategories()
    }

    fun onSearchChange(text: String) {
        _query.update { it.copy(search = text) }
        load(debounceMs = 400)
    }

    fun onCategorySelected(category: String?) {
        _query.update { it.copy(category = category) }
        load()
    }

    fun onSortSelected(sort: SortOption) {
        _query.update { it.copy(sort = sort) }
        load()
    }

    fun retry() = load()

    fun onFavoriteClick(product: Product) {
        viewModelScope.launch { toggleFavorite(product.toSummary()) }
    }

    private fun load(debounceMs: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            _uiState.value = ProductListUiState.Loading
            _uiState.value = when (val result = repository.getProducts(_query.value)) {
                is DataResult.Success -> ProductListUiState.Success(result.data)
                is DataResult.Failure -> ProductListUiState.Error(result.error)
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val result = repository.getCategories()
            if (result is DataResult.Success) _categories.value = result.data
        }
    }
}