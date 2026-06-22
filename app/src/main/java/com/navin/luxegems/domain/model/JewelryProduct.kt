package com.navin.luxegems.domain.model

import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.StockStatus
import com.navin.luxegems.domain.enums.StoneType

data class JewelryProduct(
    val id: String,
    val name: String,
    val brand: String,
    val categoryId: String,
    val categoryName: String,
    val price: Double,
    val originalPrice: Double? = null,
    val discountPercent: Int? = null,
    val description: String,
    val highlights: List<String> = emptyList(),
    val specifications: Map<String, String> = emptyMap(),
    val images: List<String> = emptyList(),
    val thumbnailUrl: String,
    val metalType: MetalType,
    val stoneType: StoneType,
    val stockStatus: StockStatus,
    val availableSizes: List<String>? = null,
    val weight: Double,
    val isFeatured: Boolean = false,
    val isNewArrival: Boolean = false,
    val isBestSeller: Boolean = false,
    val isWeddingCollection: Boolean = false,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val tags: List<String> = emptyList(),
    val careInstructions: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    val isOnSale: Boolean
        get() = discountPercent != null && discountPercent > 0

    val effectiveDiscountPercent: Int?
        get() = discountPercent ?: run {
            val original = originalPrice ?: return null
            if (original <= price) return null
            (((original - price) / original) * 100).toInt()
        }

    val isInStock: Boolean
        get() = stockStatus == StockStatus.IN_STOCK || stockStatus == StockStatus.FEW_LEFT
}
