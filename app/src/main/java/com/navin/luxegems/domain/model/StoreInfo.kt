package com.navin.luxegems.domain.model

data class StoreInfo(
    val storeName: String,
    val tagline: String,
    val address: String,
    val phoneNumber: String,
    val whatsappNumber: String,
    val email: String,
    val storeHours: String,
    val mapLat: Double = 0.0,
    val mapLng: Double = 0.0,
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val youtubeUrl: String = "",
    val certifications: List<String> = emptyList(),
    val story: String = "",
)
