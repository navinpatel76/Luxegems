package com.navin.luxegems.data.remote.dto

data class CategoryDto(
    val id: String = "",
    val name: String = "",
    val iconUrl: String = "",
    val bannerUrl: String? = null,
    val description: String = "",
    val displayOrder: Int = 0,
    val productCount: Int = 0,
    val isWeddingCategory: Boolean = false,
)
