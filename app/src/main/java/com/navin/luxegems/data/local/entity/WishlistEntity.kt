package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val product_id: String,
    val product_name: String,
    val thumbnail_url: String,
    val price: Double,
    val metal_type: String,
    val stone_type: String = "",
    val added_at: Long,
)
