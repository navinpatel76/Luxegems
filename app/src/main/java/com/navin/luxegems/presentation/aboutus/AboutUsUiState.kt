package com.navin.luxegems.presentation.aboutus

import com.navin.luxegems.domain.model.StoreInfo

data class AboutUsUiState(
    val storeName: String = "LuxeGems",
    val tagline: String = "",
    val story: String = "",
    val certifications: List<String> = emptyList(),
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val youtubeUrl: String = "",
)

fun StoreInfo.toAboutUiState(): AboutUsUiState = AboutUsUiState(
    storeName = storeName,
    tagline = tagline,
    story = story,
    certifications = certifications,
    instagramUrl = instagramUrl,
    facebookUrl = facebookUrl,
    youtubeUrl = youtubeUrl,
)
