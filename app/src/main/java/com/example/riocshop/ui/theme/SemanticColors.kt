package com.example.riocshop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun favoriteColor(): Color = if (isSystemInDarkTheme()) FavoriteDark else FavoriteLight