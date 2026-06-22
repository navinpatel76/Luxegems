package com.navin.luxegems.data.sync

import com.navin.luxegems.data.local.dao.BannerDao
import com.navin.luxegems.data.local.dao.CategoryDao
import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.mapper.ProductMapper
import com.navin.luxegems.data.sample.SampleCatalogData
import com.navin.luxegems.util.LuxeLog
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogSampleSeeder @Inject constructor(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val bannerDao: BannerDao,
) {

    suspend fun seedIfEmpty() {
        if (productDao.getProductCount() > 0) return

        val products = SampleCatalogData.products()
        productDao.insertAll(products.map(ProductMapper::domainToEntity))
        categoryDao.insertAll(SampleCatalogData.categories())
        bannerDao.insertAll(SampleCatalogData.banners())

        LuxeLog.i(TAG, "Seeded ${products.size} demo products with images for offline catalog")
    }

    companion object {
        private const val TAG = "CatalogSampleSeeder"
    }
}
