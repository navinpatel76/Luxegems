package com.navin.luxegems.presentation.contactus

data class ContactUsUiState(
    val storeName: String = "LuxeGems",
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val email: String = "",
    val address: String = "",
    val mapLat: Double = 0.0,
    val mapLng: Double = 0.0,
    val customerName: String = "",
    val customerPhone: String = "",
    val message: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
)
