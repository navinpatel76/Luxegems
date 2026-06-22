package com.navin.luxegems.data.repository

import com.navin.luxegems.data.local.dao.BannerDao
import com.navin.luxegems.data.local.preferences.CatalogSyncPreferences
import com.navin.luxegems.data.mapper.BannerMapper
import com.navin.luxegems.data.remote.firebase.FirestoreProductSource
import com.navin.luxegems.data.remote.firebase.RemoteConfigSource
import com.navin.luxegems.domain.model.Banner
import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreRepositoryImpl @Inject constructor(
    private val bannerDao: BannerDao,
    private val firestoreSource: FirestoreProductSource,
    private val remoteConfigSource: RemoteConfigSource,
    private val syncPreferences: CatalogSyncPreferences,
) : StoreRepository {

    private val storeInfoState = MutableStateFlow<StoreInfo?>(null)

    init {
        storeInfoState.value = remoteConfigSource.fetchStoreInfo()
    }

    override fun observeStoreInfo(): Flow<StoreInfo?> =
        storeInfoState.asStateFlow()

    override fun observeBanners(): Flow<List<Banner>> =
        bannerDao.getAllBanners().map { entities ->
            entities.map(BannerMapper::entityToDomain)
        }

    override suspend fun refreshStoreInfo(): Result<Unit> {
        remoteConfigSource.fetchAndActivate()
        storeInfoState.value = remoteConfigSource.fetchStoreInfo()

        return firestoreSource.getBanners().fold(
            onSuccess = { banners ->
                bannerDao.clearAll()
                if (banners.isNotEmpty()) {
                    bannerDao.insertAll(banners.map(BannerMapper::dtoToEntity))
                }
                syncPreferences.setLastBannerSyncMillis(System.currentTimeMillis())
                Result.success(Unit)
            },
            onFailure = { error -> Result.failure(error) },
        )
    }
}
