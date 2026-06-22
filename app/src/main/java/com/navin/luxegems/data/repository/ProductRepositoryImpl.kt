package com.navin.luxegems.data.repository

import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.local.dao.RecentlyViewedDao
import com.navin.luxegems.data.local.preferences.CatalogSyncPreferences
import com.navin.luxegems.data.mapper.ProductMapper
import com.navin.luxegems.data.mapper.RecentlyViewedMapper
import com.navin.luxegems.data.remote.firebase.FirestoreProductSource
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val recentlyViewedDao: RecentlyViewedDao,
    private val firestoreSource: FirestoreProductSource,
    private val syncPreferences: CatalogSyncPreferences,
) : ProductRepository {

    override fun observeFeaturedProducts(): Flow<List<JewelryProduct>> =
        productDao.getFeaturedProducts().map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override fun observeNewArrivals(): Flow<List<JewelryProduct>> =
        productDao.getNewArrivals().map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override fun observeBestSellers(): Flow<List<JewelryProduct>> =
        productDao.getBestSellers().map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override fun observeWeddingCollection(): Flow<List<JewelryProduct>> =
        productDao.getWeddingCollection().map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override fun observeProductsByCategory(categoryId: String): Flow<List<JewelryProduct>> =
        productDao.getProductsByCategory(categoryId).map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override fun observeAllProducts(): Flow<List<JewelryProduct>> =
        productDao.getAllProducts().map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }

    override suspend fun getProductById(productId: String): Result<JewelryProduct> = runCatching {
        val entity = productDao.getProductByIdOnce(productId)
            ?: error("Product not found: $productId")
        recordRecentlyViewed(productId)
        ProductMapper.entityToDomain(entity)
    }

    override suspend fun searchProducts(query: String): Result<List<JewelryProduct>> = runCatching {
        productDao.searchProducts(query.trim())
            .first()
            .map(ProductMapper::entityToDomain)
    }

    override suspend fun refreshCatalog(): Result<Unit> =
        syncFromRemote(force = true, failSilently = false)

    suspend fun syncIfStale(): Result<Unit> {
        val lastSync = syncPreferences.getLastProductSyncMillis()
        val isStale = lastSync == 0L ||
            (System.currentTimeMillis() - lastSync) > STALE_SYNC_INTERVAL_MILLIS
        if (!isStale) return Result.success(Unit)
        return syncFromRemote(force = false, failSilently = true)
    }

    private suspend fun syncFromRemote(force: Boolean, failSilently: Boolean): Result<Unit> {
        val lastSync = syncPreferences.getLastProductSyncMillis()
        val remoteResult = if (force || lastSync == 0L) {
            firestoreSource.getAllProducts()
        } else {
            firestoreSource.getProductsUpdatedSince(lastSync)
        }

        return remoteResult.fold(
            onSuccess = { products ->
                if (products.isNotEmpty()) {
                    val entities = products.map(ProductMapper::dtoToEntity)
                    productDao.insertAll(entities)
                } else if (force && lastSync == 0L) {
                    // First sync returned empty — keep cache empty without error.
                }
                syncPreferences.setLastProductSyncMillis(System.currentTimeMillis())
                Result.success(Unit)
            },
            onFailure = { error ->
                if (failSilently) {
                    Result.success(Unit)
                } else {
                    Result.failure(error)
                }
            },
        )
    }

    private suspend fun recordRecentlyViewed(productId: String) {
        recentlyViewedDao.insert(RecentlyViewedMapper.toEntity(productId))
        recentlyViewedDao.pruneOld()
    }

    companion object {
        private val STALE_SYNC_INTERVAL_MILLIS = 2.hours.inWholeMilliseconds
    }
}
