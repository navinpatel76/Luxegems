package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductByIdUseCase @Inject constructor(
    private val productRepository: ProductRepository,
) {
    suspend operator fun invoke(productId: String): Result<JewelryProduct> =
        productRepository.getProductById(productId)
}
