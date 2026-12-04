package com.example.riocshop.data.remote

import com.example.riocshop.data.remote.dto.ProductDto
import com.example.riocshop.data.remote.dto.ProductsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int,
        @Query("sortBy") sortBy: String?,
        @Query("order") order: String?
    ): ProductsResponseDto

    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String?,
        @Query("order") order: String?
    ): ProductsResponseDto

    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String,
        @Query("sortBy") sortBy: String?,
        @Query("order") order: String?
    ): ProductsResponseDto

    @GET("products/category-list")
    suspend fun getCategoryList(): List<String>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto
}