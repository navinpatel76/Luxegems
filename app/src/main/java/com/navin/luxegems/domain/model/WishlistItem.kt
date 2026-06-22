package com.navin.luxegems.domain.model

data class WishlistItem(
    val productId: String,
    val productName: String,
    val thumbnailUrl: String,
    val price: Double,
    val metalType: String,
    val stoneType: String = "",
    val addedAt: Long = System.currentTimeMillis(),
)
