package com.example.riocshop.data.repository

import com.example.riocshop.data.local.CartDao
import com.example.riocshop.data.mapper.toCartEntity
import com.example.riocshop.data.mapper.toDomain
import com.example.riocshop.domain.model.AddToCartResult
import com.example.riocshop.domain.model.Cart
import com.example.riocshop.domain.model.ProductSummary
import com.example.riocshop.domain.repository.AuthRepository
import com.example.riocshop.domain.repository.CartRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val dao: CartDao,
    private val authRepository: AuthRepository
) : CartRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCart(): Flow<Cart?> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user == null) flowOf(null)
            else dao.observeItems(user.id).map { items -> Cart(items.map { it.toDomain() }) }
        }

    override fun observeItemCount(): Flow<Int> = observeCart().map { it?.itemCount ?: 0 }

    override suspend fun addItem(product: ProductSummary): AddToCartResult {
        val user = authRepository.currentUser.first() ?: return AddToCartResult.LOGIN_REQUIRED
        dao.addOrIncrement(product.toCartEntity(user.id, System.currentTimeMillis()))
        return AddToCartResult.ADDED
    }

    override suspend fun updateQuantity(productId: Int, quantity: Int) {
        val user = authRepository.currentUser.first() ?: return
        if (quantity <= 0) dao.delete(user.id, productId)
        else dao.setQuantity(user.id, productId, quantity.coerceAtMost(MAX_QUANTITY))
    }

    override suspend fun removeItem(productId: Int) {
        val user = authRepository.currentUser.first() ?: return
        dao.delete(user.id, productId)
    }

    override suspend fun clear() {
        val user = authRepository.currentUser.first() ?: return
        dao.clear(user.id)
    }

    private companion object {
        const val MAX_QUANTITY = 99
    }
}