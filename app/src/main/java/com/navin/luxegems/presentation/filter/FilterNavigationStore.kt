package com.navin.luxegems.presentation.filter

import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterNavigationStore @Inject constructor() {

    var filterState: FilterState = FilterState()
    var categoryId: String = "all"
    var allProducts: List<JewelryProduct> = emptyList()
    var pendingApply: Boolean = false

    fun stageForFilter(
        filter: FilterState,
        categoryId: String,
        products: List<JewelryProduct>,
    ) {
        this.filterState = filter
        this.categoryId = categoryId
        this.allProducts = products
        pendingApply = false
    }

    fun commitFilter(filter: FilterState) {
        this.filterState = filter
        pendingApply = true
    }

    fun consumeAppliedFilter(): FilterState? {
        if (!pendingApply) return null
        pendingApply = false
        return filterState
    }

    /**
     * Only returns a pending filter when it was applied from the same list context
     * (e.g. rings filter applies back to rings list, not to a different category).
     */
    fun consumeAppliedFilterFor(expectedCategoryId: String): FilterState? {
        if (!pendingApply) return null
        if (categoryId != expectedCategoryId) return null
        pendingApply = false
        return filterState
    }
}
