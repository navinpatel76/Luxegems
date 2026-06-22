package com.navin.luxegems.data.remote.dto

data class BannerDto(
    val id: String = "",
    val imageUrl: String = "",
    val title: String = "",
    val subtitle: String = "",
    val buttonText: String = "Shop Now",
    val linkType: String = "",
    val linkId: String? = null,
    val displayOrder: Int = 0,
)
