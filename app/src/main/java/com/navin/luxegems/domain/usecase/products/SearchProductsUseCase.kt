package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.repository.ProductRepository
import com.navin.luxegems.domain.util.ProductFilterSortEngine
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository,
) {
    suspend operator fun invoke(query: String): Result<List<JewelryProduct>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return Result.success(emptyList())
        }
        return productRepository.searchProducts(trimmed)
    }

    /** Local search against an in-memory list (e.g. cached catalog). */
    fun invokeLocal(products: List<JewelryProduct>, query: String): List<JewelryProduct> =
        ProductFilterSortEngine.search(products, query)
}
