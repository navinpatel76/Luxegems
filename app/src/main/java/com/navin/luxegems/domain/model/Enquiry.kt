package com.navin.luxegems.domain.model

object EnquiryStatus {
    const val NEW = "new"
    const val CONTACTED = "contacted"
    const val CLOSED = "closed"
}

data class Enquiry(
    val id: String,
    val productId: String,
    val productName: String,
    val productPrice: Double,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String? = null,
    val ringSize: String? = null,
    val message: String = "",
    val status: String = EnquiryStatus.NEW,
    val createdAt: Long = System.currentTimeMillis(),
)
