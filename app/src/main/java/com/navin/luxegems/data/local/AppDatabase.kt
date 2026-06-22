package com.navin.luxegems.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.navin.luxegems.data.local.converters.RoomTypeConverters
import com.navin.luxegems.data.local.dao.BannerDao
import com.navin.luxegems.data.local.dao.CategoryDao
import com.navin.luxegems.data.local.dao.EnquiryDao
import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.local.dao.RecentlyViewedDao
import com.navin.luxegems.data.local.dao.WishlistDao
import com.navin.luxegems.data.local.entity.BannerEntity
import com.navin.luxegems.data.local.entity.CategoryEntity
import com.navin.luxegems.data.local.entity.EnquiryEntity
import com.navin.luxegems.data.local.entity.ProductEntity
import com.navin.luxegems.data.local.entity.RecentlyViewedEntity
import com.navin.luxegems.data.local.entity.WishlistEntity

@Database(
    entities = [
        ProductEntity::class,
        CategoryEntity::class,
        WishlistEntity::class,
        BannerEntity::class,
        EnquiryEntity::class,
        RecentlyViewedEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(RoomTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun bannerDao(): BannerDao
    abstract fun enquiryDao(): EnquiryDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
}
