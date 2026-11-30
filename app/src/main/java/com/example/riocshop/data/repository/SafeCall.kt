package com.example.riocshop.data.repository

import com.example.riocshop.domain.model.AppError
import com.example.riocshop.domain.model.DataResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

internal suspend fun <T> safeCall(block: suspend () -> T): DataResult<T> =
    try {
        DataResult.Success(block())
    } catch (e: CancellationException) {
        throw e // ne jamais avaler l'annulation d'une coroutine
    } catch (e: IOException) {
        DataResult.Failure(AppError.Network)
    } catch (e: HttpException) {
        DataResult.Failure(AppError.Http(e.code()))
    } catch (e: Exception) {
        DataResult.Failure(AppError.Unknown)
    }