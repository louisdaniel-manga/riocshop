package com.example.riocshop.data.repository

import com.example.riocshop.data.mapper.toDomain
import com.example.riocshop.data.remote.ProductApi
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi
) : ProductRepository {

    override suspend fun getProducts(limit: Int, skip: Int): DataResult<List<Product>> =
        safeCall { api.getProducts(limit, skip).products.map { it.toDomain() } }

    override suspend fun getProduct(id: Int): DataResult<Product> =
        safeCall { api.getProduct(id).toDomain() }

    override suspend fun searchProducts(query: String): DataResult<List<Product>> =
        safeCall { api.searchProducts(query).products.map { it.toDomain() } }
}