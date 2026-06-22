package com.navin.luxegems.domain.model

import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.enums.StoneType

data class FilterState(
    val selectedCategories: Set<String> = emptySet(),
    val selectedMetalTypes: Set<MetalType> = emptySet(),
    val selectedStoneTypes: Set<StoneType> = emptySet(),
    val selectedBrands: Set<String> = emptySet(),
    val priceRange: ClosedFloatingPointRange<Float> = DEFAULT_PRICE_RANGE,
    val selectedSizes: Set<String> = emptySet(),
    val minRating: Float = 0f,
    val sortOption: SortOption = SortOption.POPULAR,
    val showInStockOnly: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = selectedCategories.isNotEmpty() ||
            selectedMetalTypes.isNotEmpty() ||
            selectedStoneTypes.isNotEmpty() ||
            selectedBrands.isNotEmpty() ||
            priceRange != DEFAULT_PRICE_RANGE ||
            selectedSizes.isNotEmpty() ||
            minRating > 0f ||
            showInStockOnly

    val activeFilterCount: Int
        get() = listOf(
            selectedCategories.isNotEmpty(),
            selectedMetalTypes.isNotEmpty(),
            selectedStoneTypes.isNotEmpty(),
            selectedBrands.isNotEmpty(),
            priceRange != DEFAULT_PRICE_RANGE,
            selectedSizes.isNotEmpty(),
            minRating > 0f,
            showInStockOnly,
        ).count { it }

    companion object {
        val DEFAULT_PRICE_RANGE: ClosedFloatingPointRange<Float> = 0f..500_000f
    }
}
