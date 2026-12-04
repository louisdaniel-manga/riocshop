package com.example.riocshop.di

import com.example.riocshop.data.repository.AuthRepositoryImpl
import com.example.riocshop.data.repository.CartRepositoryImpl
import com.example.riocshop.data.repository.FavoritesRepositoryImpl
import com.example.riocshop.data.repository.ProductRepositoryImpl
import com.example.riocshop.domain.repository.AuthRepository
import com.example.riocshop.domain.repository.CartRepository
import com.example.riocshop.domain.repository.FavoritesRepository
import com.example.riocshop.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl) : FavoritesRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository
}