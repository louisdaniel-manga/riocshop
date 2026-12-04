package com.example.riocshop.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.riocshop.R
import com.example.riocshop.domain.model.AppError

@Composable
fun AppError.message(): String = when (this) {
    AppError.Network -> stringResource(R.string.error_network)
    is AppError.Http -> stringResource(R.string.error_http, code)
    AppError.InvalidCredentials -> stringResource(R.string.error_invalid_credentials)
    AppError.Unknown -> stringResource(R.string.error_unknown)
}