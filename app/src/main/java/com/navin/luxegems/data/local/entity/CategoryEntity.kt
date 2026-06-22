package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon_url: String,
    val banner_url: String?,
    val description: String,
    val display_order: Int,
    val product_count: Int,
    val is_wedding_category: Boolean,
)
