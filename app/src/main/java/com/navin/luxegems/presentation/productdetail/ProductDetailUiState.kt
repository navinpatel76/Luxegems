package com.navin.luxegems.presentation.productdetail

import com.navin.luxegems.domain.model.JewelryProduct

data class ProductDetailUiState(
    val product: JewelryProduct? = null,
    val selectedImageIndex: Int = 0,
    val selectedSize: String? = null,
    val isInWishlist: Boolean = false,
    val relatedProducts: List<JewelryProduct> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class ProductDetailContactActions(
    val whatsAppMessage: String = "",
    val whatsAppUri: String = "",
    val callUri: String = "",
)
