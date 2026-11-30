package com.example.riocshop.domain.repository

import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(limit: Int = 30, skip: Int = 0) : DataResult<List<Product>>
    suspend fun getProduct(id: Int) : DataResult<Product>
    suspend fun searchProducts(query: String) : DataResult<List<Product>>
}