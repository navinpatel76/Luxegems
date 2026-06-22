package com.navin.luxegems.domain.model

data class Banner(
    val id: String,
    val imageUrl: String,
    val title: String,
    val subtitle: String = "",
    val buttonText: String = "Shop Now",
    val linkType: String,
    val linkId: String? = null,
    val displayOrder: Int = 0,
)
