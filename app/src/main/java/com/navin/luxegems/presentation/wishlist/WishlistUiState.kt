package com.navin.luxegems.presentation.wishlist

import com.navin.luxegems.domain.model.WishlistItem

data class WishlistUiState(
    val items: List<WishlistItem> = emptyList(),
    val quantities: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = true,
    val isEditMode: Boolean = false,
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val promoDiscountPercent: Int = 0,
) {
    val itemCount: Int get() = items.size

    val subtotal: Double
        get() = items.sumOf { item ->
            val qty = quantities[item.productId] ?: 1
            item.price * qty
        }

    val estimatedTax: Double get() = subtotal * TAX_RATE

    val total: Double
        get() {
            val discount = if (promoApplied) subtotal * promoDiscountPercent / 100.0 else 0.0
            return subtotal - discount + estimatedTax
        }

    companion object {
        const val TAX_RATE = 0.07
    }
}
