package com.navin.luxegems.domain.repository

import com.navin.luxegems.domain.model.Banner
import com.navin.luxegems.domain.model.StoreInfo
import kotlinx.coroutines.flow.Flow

interface StoreRepository {
    fun observeStoreInfo(): Flow<StoreInfo?>
    fun observeBanners(): Flow<List<Banner>>
    suspend fun refreshStoreInfo(): Result<Unit>
}
