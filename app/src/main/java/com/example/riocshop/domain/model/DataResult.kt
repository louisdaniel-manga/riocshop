package com.example.riocshop.domain.model

import android.app.ApplicationErrorReport

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: AppError) : DataResult<Nothing>
}

sealed interface AppError{
    data object Network : AppError
    data class Http(val code: Int) : AppError
    data object InvalidCredentials : AppError
    data object Unknown : AppError
}