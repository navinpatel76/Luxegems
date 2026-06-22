package com.navin.luxegems.domain.usecase.store

import com.navin.luxegems.domain.model.Banner
import com.navin.luxegems.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBannersUseCase @Inject constructor(
    private val storeRepository: StoreRepository,
) {
    operator fun invoke(): Flow<List<Banner>> = storeRepository.observeBanners()
}
