package com.navin.luxegems.domain.model

data class JewelryCategory(
    val id: String,
    val name: String,
    val iconUrl: String,
    val bannerUrl: String? = null,
    val description: String = "",
    val displayOrder: Int = 0,
    val productCount: Int = 0,
    val isWeddingCategory: Boolean = false,
)
