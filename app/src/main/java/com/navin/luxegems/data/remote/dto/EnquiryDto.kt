package com.navin.luxegems.data.remote.dto

data class EnquiryDto(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String? = null,
    val ringSize: String? = null,
    val message: String = "",
    val status: String = "new",
    val createdAt: Long = System.currentTimeMillis(),
)
