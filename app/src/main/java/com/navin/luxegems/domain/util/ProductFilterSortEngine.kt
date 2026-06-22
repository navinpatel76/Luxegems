package com.navin.luxegems.domain.util

import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.enums.StockStatus
import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct

object ProductFilterSortEngine {

    fun apply(products: List<JewelryProduct>, filter: FilterState): List<JewelryProduct> {
        return products
            .filter { product -> matchesFilter(product, filter) }
            .let { filtered -> sortProducts(filtered, filter.sortOption) }
    }

    private fun matchesFilter(product: JewelryProduct, filter: FilterState): Boolean {
        if (filter.selectedCategories.isNotEmpty() &&
            product.categoryId !in filter.selectedCategories
        ) {
            return false
        }
        if (filter.selectedMetalTypes.isNotEmpty() &&
            product.metalType !in filter.selectedMetalTypes
        ) {
            return false
        }
        if (filter.selectedStoneTypes.isNotEmpty() &&
            product.stoneType !in filter.selectedStoneTypes
        ) {
            return false
        }
        if (filter.selectedBrands.isNotEmpty() &&
            product.brand !in filter.selectedBrands
        ) {
            return false
        }
        if (product.price.toFloat() !in filter.priceRange) {
            return false
        }
        if (filter.selectedSizes.isNotEmpty()) {
            val sizes = product.availableSizes.orEmpty()
            if (sizes.none { it in filter.selectedSizes }) return false
        }
        if (product.rating < filter.minRating) {
            return false
        }
        if (filter.showInStockOnly &&
            product.stockStatus !in setOf(StockStatus.IN_STOCK, StockStatus.FEW_LEFT)
        ) {
            return false
        }
        return true
    }

    fun sortProducts(products: List<JewelryProduct>, sortOption: SortOption): List<JewelryProduct> =
        when (sortOption) {
            SortOption.POPULAR -> products.sortedWith(
                compareByDescending<JewelryProduct> { it.isBestSeller }
                    .thenByDescending { it.isFeatured }
                    .thenByDescending { it.rating }
                    .thenByDescending { it.reviewCount },
            )
            SortOption.PRICE_LOW_HIGH -> products.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> products.sortedByDescending { it.price }
            SortOption.NEWEST -> products.sortedByDescending { it.createdAt }
            SortOption.RATING -> products.sortedWith(
                compareByDescending<JewelryProduct> { it.rating }
                    .thenByDescending { it.reviewCount },
            )
            SortOption.WEIGHT_LOW_HIGH -> products.sortedBy { it.weight }
        }

    fun search(products: List<JewelryProduct>, query: String): List<JewelryProduct> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return products
        return products.filter { product ->
            product.name.lowercase().contains(normalized) ||
                product.brand.lowercase().contains(normalized) ||
                product.categoryName.lowercase().contains(normalized) ||
                product.description.lowercase().contains(normalized) ||
                product.tags.any { it.lowercase().contains(normalized) } ||
                product.metalType.displayName.lowercase().contains(normalized) ||
                product.stoneType.displayName.lowercase().contains(normalized)
        }
    }
}
