package com.example.riocshop.ui.screens.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.riocshop.R
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.Review
import com.example.riocshop.ui.components.ErrorView
import com.example.riocshop.ui.components.FavoriteButton
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SnackbarHost

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onLoginRequired: () -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val addedMessage = stringResource(R.string.cart_added)
    val viewLabel = stringResource(R.string.cart_view)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProductDetailEvent.LoginRequired -> onLoginRequired()
                ProductDetailEvent.AddedToCart -> {
                    val result = snackbarHostState.showSnackbar(
                        message = addedMessage,
                        actionLabel = viewLabel,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) onOpenCart()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (state is ProductDetailUiState.Success) {
                        FavoriteButton(isFavorite = isFavorite, onClick = viewModel::onFavoriteClick)
                    }
                }
            )
        },
        bottomBar = {
            (state as? ProductDetailUiState.Success)?.let { success ->
                Button(
                    onClick = viewModel::onAddToCartClick,
                    enabled = success.product.stock > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                ) {
                    Text(stringResource(R.string.detail_add_to_cart))
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when (val s = state) {
                ProductDetailUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                is ProductDetailUiState.Error -> ErrorView(
                    error = s.error,
                    onRetry = viewModel::loadProduct,
                    modifier = Modifier.align(Alignment.Center)
                )
                is ProductDetailUiState.Success -> ProductDetailBody(s.product)
            }
        }
    }
}

@Composable
private fun ProductDetailBody(product: Product) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ImageGallery(
            images = product.images.ifEmpty { listOf(product.thumbnail) },
            title = product.title
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(product.title, style = MaterialTheme.typography.headlineSmall)
            product.brand?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = mutedColor())
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.price_format, product.price),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (product.discountPercentage > 0) {
                    Text(
                        text = stringResource(R.string.detail_discount, product.discountPercentage),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(stringResource(R.string.rating_format, product.rating))
            Text(
                text = if (product.stock > 0) stringResource(R.string.detail_in_stock, product.stock)
                else stringResource(R.string.detail_out_of_stock),
                color = if (product.stock > 0) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.error
            )
            Text(product.category, style = MaterialTheme.typography.labelMedium, color = mutedColor())

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(product.description, style = MaterialTheme.typography.bodyLarge)

            if (product.reviews.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(stringResource(R.string.detail_reviews), style = MaterialTheme.typography.titleMedium)
                product.reviews.forEach { ReviewItem(it) }
            }
        }
    }
}

@Composable
private fun ImageGallery(images: List<String>, title: String) {
    val pagerState = rememberPagerState { images.size }
    Box(Modifier.fillMaxWidth().height(320.dp)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            AsyncImage(
                model = images[page],
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (images.size > 1) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(images.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        Modifier
                            .size(if (selected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "${review.reviewerName} · " + stringResource(R.string.rating_format, review.rating.toDouble()),
            style = MaterialTheme.typography.labelLarge
        )
        Text(review.comment, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun mutedColor(): Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)