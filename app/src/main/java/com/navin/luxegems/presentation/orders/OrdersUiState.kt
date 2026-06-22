package com.navin.luxegems.presentation.orders

import com.navin.luxegems.domain.model.Enquiry

data class EnquiryHistoryItem(
    val enquiry: Enquiry,
    val thumbnailUrl: String = "",
)

data class OrdersUiState(
    val items: List<EnquiryHistoryItem> = emptyList(),
    val storePhone: String = "",
    val isLoading: Boolean = true,
)
