package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeddingCollectionUseCase @Inject constructor(
    private val productRepository: ProductRepository,
) {
    operator fun invoke(): Flow<List<JewelryProduct>> =
        productRepository.observeWeddingCollection()
}
