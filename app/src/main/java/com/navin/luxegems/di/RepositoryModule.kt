package com.navin.luxegems.di

import com.navin.luxegems.data.repository.CategoryRepositoryImpl
import com.navin.luxegems.data.repository.EnquiryRepositoryImpl
import com.navin.luxegems.data.repository.ProductRepositoryImpl
import com.navin.luxegems.data.repository.StoreRepositoryImpl
import com.navin.luxegems.data.repository.WishlistRepositoryImpl
import com.navin.luxegems.domain.repository.CategoryRepository
import com.navin.luxegems.domain.repository.EnquiryRepository
import com.navin.luxegems.domain.repository.ProductRepository
import com.navin.luxegems.domain.repository.StoreRepository
import com.navin.luxegems.domain.repository.WishlistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        impl: ProductRepositoryImpl,
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindWishlistRepository(
        impl: WishlistRepositoryImpl,
    ): WishlistRepository

    @Binds
    @Singleton
    abstract fun bindEnquiryRepository(
        impl: EnquiryRepositoryImpl,
    ): EnquiryRepository

    @Binds
    @Singleton
    abstract fun bindStoreRepository(
        impl: StoreRepositoryImpl,
    ): StoreRepository
}
