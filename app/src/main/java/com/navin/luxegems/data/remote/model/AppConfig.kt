package com.navin.luxegems.data.remote.model

data class AppConfig(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val minVersionCode: Int = 1,
    val minVersionName: String = "1.0",
    val catalogSyncIntervalHours: Long = 2L,
    val showPrices: Boolean = true,
    val currencySymbol: String = "₹",
    val featuredCategoryId: String = "rings",
)
