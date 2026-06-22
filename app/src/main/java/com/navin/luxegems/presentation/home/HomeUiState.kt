package com.navin.luxegems.presentation.home

import com.navin.luxegems.domain.model.Banner
import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.StoreInfo

data class HomeUiState(
    val banners: List<Banner> = emptyList(),
    val categories: List<JewelryCategory> = emptyList(),
    val featuredProducts: List<JewelryProduct> = emptyList(),
    val newArrivals: List<JewelryProduct> = emptyList(),
    val bestSellers: List<JewelryProduct> = emptyList(),
    val weddingCollection: List<JewelryProduct> = emptyList(),
    val storeInfo: StoreInfo? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)
