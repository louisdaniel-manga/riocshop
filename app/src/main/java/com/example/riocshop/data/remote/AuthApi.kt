package com.example.riocshop.data.remote

import com.example.riocshop.data.remote.dto.LoginRequestDto
import com.example.riocshop.data.remote.dto.LoginResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto
}