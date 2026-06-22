package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.data.local.dao.ProductDao
import com.navin.luxegems.data.mapper.ProductMapper
import com.navin.luxegems.domain.model.JewelryProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetRecentlyViewedUseCase @Inject constructor(
    private val productDao: ProductDao,
) {
    operator fun invoke(limit: Int = 20): Flow<List<JewelryProduct>> =
        productDao.getRecentlyViewedProducts(limit).map { entities ->
            entities.map(ProductMapper::entityToDomain)
        }
}
