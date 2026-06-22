package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val image_url: String,
    val title: String,
    val subtitle: String,
    val button_text: String,
    val link_type: String,
    val link_id: String?,
    val display_order: Int,
)
