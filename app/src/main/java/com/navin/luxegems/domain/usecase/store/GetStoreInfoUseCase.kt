package com.navin.luxegems.domain.usecase.store

import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import javax.inject.Inject

class GetStoreInfoUseCase @Inject constructor(
    private val storeRepository: StoreRepository,
) {
    operator fun invoke(): Flow<StoreInfo> =
        storeRepository.observeStoreInfo().filterNotNull()
}
