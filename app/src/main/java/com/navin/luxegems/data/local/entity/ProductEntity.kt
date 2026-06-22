package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.StoneType
import com.navin.luxegems.domain.enums.StockStatus

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["category_id"]),
        Index(value = ["is_featured"]),
        Index(value = ["is_new_arrival"]),
        Index(value = ["is_best_seller"]),
        Index(value = ["is_wedding_collection"]),
        Index(value = ["updated_at"]),
    ],
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String,
    val category_id: String,
    val category_name: String,
    val price: Double,
    val original_price: Double?,
    val discount_percent: Int?,
    val description: String,
    val highlights: List<String>,
    val specifications: Map<String, String>,
    val images: List<String>,
    val thumbnail_url: String,
    val metal_type: MetalType,
    val stone_type: StoneType,
    val stock_status: StockStatus,
    val available_sizes: List<String>?,
    val weight: Double,
    val is_featured: Boolean,
    val is_new_arrival: Boolean,
    val is_best_seller: Boolean,
    val is_wedding_collection: Boolean,
    val rating: Float,
    val review_count: Int,
    val tags: List<String>,
    val care_instructions: String,
    val created_at: Long,
    val updated_at: Long,
)
