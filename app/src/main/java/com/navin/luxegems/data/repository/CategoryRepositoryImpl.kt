package com.navin.luxegems.data.repository

import com.navin.luxegems.data.local.dao.CategoryDao
import com.navin.luxegems.data.local.preferences.CatalogSyncPreferences
import com.navin.luxegems.data.mapper.CategoryMapper
import com.navin.luxegems.data.remote.firebase.FirestoreProductSource
import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val firestoreSource: FirestoreProductSource,
    private val syncPreferences: CatalogSyncPreferences,
) : CategoryRepository {

    override fun observeCategories(): Flow<List<JewelryCategory>> =
        categoryDao.getAllCategories().map { entities ->
            entities.map(CategoryMapper::entityToDomain)
        }

    override suspend fun getCategoryById(categoryId: String): Result<JewelryCategory> = runCatching {
        val entity = categoryDao.getCategoryById(categoryId)
            ?: error("Category not found: $categoryId")
        CategoryMapper.entityToDomain(entity)
    }

    override suspend fun refreshCategories(): Result<Unit> =
        syncFromRemote(failSilently = false)

    suspend fun syncIfStale(): Result<Unit> {
        val lastSync = syncPreferences.getLastCategorySyncMillis()
        val isStale = lastSync == 0L ||
            (System.currentTimeMillis() - lastSync) > STALE_SYNC_INTERVAL_MILLIS
        if (!isStale) return Result.success(Unit)
        return syncFromRemote(failSilently = true)
    }

    private suspend fun syncFromRemote(failSilently: Boolean): Result<Unit> =
        firestoreSource.getCategories().fold(
            onSuccess = { categories ->
                categoryDao.clearAll()
                if (categories.isNotEmpty()) {
                    categoryDao.insertAll(categories.map(CategoryMapper::dtoToEntity))
                }
                syncPreferences.setLastCategorySyncMillis(System.currentTimeMillis())
                Result.success(Unit)
            },
            onFailure = { error ->
                if (failSilently) Result.success(Unit) else Result.failure(error)
            },
        )

    companion object {
        private val STALE_SYNC_INTERVAL_MILLIS = 2.hours.inWholeMilliseconds
    }
}
