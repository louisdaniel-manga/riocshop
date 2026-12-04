package com.example.riocshop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CartDao {

    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY addedAt")
    abstract fun observeItems(userId: Int): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId")
    abstract suspend fun find(userId: Int, productId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(entity: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE userId = :userId AND productId = :productId")
    abstract suspend fun setQuantity(userId: Int, productId: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE userId = :userId AND productId = :productId")
    abstract suspend fun delete(userId: Int, productId: Int)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    abstract suspend fun clear(userId: Int)

    @Transaction
    open suspend fun addOrIncrement(entity: CartItemEntity) {
        val existing = find(entity.userId, entity.productId)
        insert(existing?.copy(quantity = existing.quantity + 1) ?: entity)
    }
}