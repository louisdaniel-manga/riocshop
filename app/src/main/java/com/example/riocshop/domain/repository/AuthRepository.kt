package com.example.riocshop.domain.repository

import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun login(username: String, password: String): DataResult<User>
    suspend fun logout()
}
