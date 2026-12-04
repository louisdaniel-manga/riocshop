package com.example.riocshop.domain.repository

import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.ProductQuery

interface ProductRepository {
    suspend fun getProducts(query: ProductQuery = ProductQuery()) : DataResult<List<Product>>
    suspend fun getProduct(id: Int) : DataResult<Product>
    suspend fun getCategories(): DataResult<List<String>>
}