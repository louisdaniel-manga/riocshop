package com.example.riocshop.data.repository

import com.example.riocshop.data.mapper.toApiParams
import com.example.riocshop.data.mapper.toDomain
import com.example.riocshop.data.remote.ProductApi
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.Product
import com.example.riocshop.domain.model.ProductQuery
import com.example.riocshop.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi
) : ProductRepository {

    override suspend fun getProducts(query: ProductQuery): DataResult<List<Product>> = safeCall {
        val (sortBy, order) = query.sort.toApiParams()
        val searching = query.search.isNotBlank()

        val response = when {
            searching -> api.searchProducts(query.search.trim(), sortBy, order)
            query.category != null -> api.getProductsByCategory(query.category, sortBy, order)
            else -> api.getProducts(query.limit, query.skip, sortBy, order)
        }

        val products = response.products.map { it.toDomain() }
        // L'API ne combine pas recherche et catégorie : on filtre ici.
        if (searching && query.category != null) {
            products.filter { it.category == query.category }
        } else {
            products
        }
    }

    override suspend fun getProduct(id: Int): DataResult<Product> =
        safeCall { api.getProduct(id).toDomain() }

    override suspend fun getCategories(): DataResult<List<String>> =
        safeCall { api.getCategoryList() }
}