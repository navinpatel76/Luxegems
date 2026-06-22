package com.navin.luxegems.presentation.productlist

import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct

enum class ViewType {
    GRID,
    LIST,
}

data class ProductListUiState(
    val categoryName: String = "",
    val allProducts: List<JewelryProduct> = emptyList(),
    val displayProducts: List<JewelryProduct> = emptyList(),
    val filterState: FilterState = FilterState(),
    val activeFilterCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val refreshError: String? = null,
    val viewType: ViewType = ViewType.GRID,
    val error: String? = null,
)
