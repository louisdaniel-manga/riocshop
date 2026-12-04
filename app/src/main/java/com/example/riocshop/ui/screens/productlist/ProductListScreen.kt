package com.example.riocshop.ui.screens.productlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.riocshop.R
import com.example.riocshop.domain.model.AppError
import com.example.riocshop.domain.model.Product
import com.example.riocshop.ui.components.ErrorView
import com.example.riocshop.ui.components.ProductCard
import com.example.riocshop.ui.theme.RiocShopTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    modifier: Modifier = Modifier,
    onProductClick: (Int) -> Unit = {},
    viewModel: ProductListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val query by viewModel.query.collectAsState()
    val categories by viewModel.categories.collectAsState()
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.app_name)) })
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            FilterBar(
                query = query,
                categories = categories,
                onSearchChange = viewModel::onSearchChange,
                onCategorySelected = viewModel::onCategorySelected,
                onSortSelected = viewModel::onSortSelected
            )
            ProductListContent(
                state = state,
                favoriteIds = favoriteIds,
                onRetry = viewModel::retry,
                onProductClick = onProductClick,
                onFavoriteClick = viewModel::onFavoriteClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ProductListContent(
    state: ProductListUiState,
    favoriteIds: Set<Int>,
    onRetry: () -> Unit,
    onProductClick: (Int) -> Unit,
    onFavoriteClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state) {
            ProductListUiState.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )

            is ProductListUiState.Error -> ErrorView(
                error = state.error,
                onRetry = onRetry,
                modifier = Modifier.align(Alignment.Center)
            )

            is ProductListUiState.Success ->
                if (state.products.isEmpty()) {
                Text(text = stringResource(R.string.list_empty),
                    modifier = Modifier.align(Alignment.Center).padding(24.dp))
            }
            else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(
                            title = product.title,
                            price = product.price,
                            rating = product.rating,
                            thumbnail = product.thumbnail,
                            isFavorite = product.id in favoriteIds,
                            onClick = { onProductClick(product.id) },
                            onFavoriteClick = { onFavoriteClick(product) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    RiocShopTheme {
        ProductListContent(
            state = ProductListUiState.Error(AppError.Network),
            favoriteIds = emptySet(),
            onRetry = {},
            onProductClick = {},
            onFavoriteClick = {}
        )
    }
}