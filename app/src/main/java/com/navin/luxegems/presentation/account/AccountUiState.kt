package com.navin.luxegems.presentation.account

data class AccountUiState(
    val tagline: String = "Curated Fine Jewelry",
    val lastCatalogUpdateMillis: Long = 0L,
    val isRefreshing: Boolean = false,
    val refreshMessage: String? = null,
    val appVersion: String = "1.0.0",
)
