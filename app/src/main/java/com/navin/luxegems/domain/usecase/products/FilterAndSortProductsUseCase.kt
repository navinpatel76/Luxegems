package com.navin.luxegems.domain.usecase.products

import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.util.ProductFilterSortEngine
import javax.inject.Inject

class FilterAndSortProductsUseCase @Inject constructor() {
    operator fun invoke(
        products: List<JewelryProduct>,
        filter: FilterState,
    ): List<JewelryProduct> = ProductFilterSortEngine.apply(products, filter)
}
