package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recently_viewed",
    indices = [Index(value = ["viewed_at"])],
)
data class RecentlyViewedEntity(
    @PrimaryKey val product_id: String,
    val viewed_at: Long,
)
