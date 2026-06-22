package com.navin.luxegems.di

import android.content.Context
import androidx.room.Room
import com.navin.luxegems.data.local.AppDatabase
import com.navin.luxegems.data.local.dao.BannerDao
import com.navin.luxegems.data.local.dao.CategoryDao
import com.navin.luxegems.data.local.dao.EnquiryDao
import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.local.dao.RecentlyViewedDao
import com.navin.luxegems.data.local.dao.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "luxegems.db",
    ).fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao = database.productDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideWishlistDao(database: AppDatabase): WishlistDao = database.wishlistDao()

    @Provides
    fun provideBannerDao(database: AppDatabase): BannerDao = database.bannerDao()

    @Provides
    fun provideEnquiryDao(database: AppDatabase): EnquiryDao = database.enquiryDao()

    @Provides
    fun provideRecentlyViewedDao(database: AppDatabase): RecentlyViewedDao =
        database.recentlyViewedDao()
}
