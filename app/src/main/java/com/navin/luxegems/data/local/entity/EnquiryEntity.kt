package com.navin.luxegems.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "enquiries",
    indices = [Index(value = ["created_at"])],
)
data class EnquiryEntity(
    @PrimaryKey val id: String,
    val product_id: String,
    val product_name: String,
    val product_price: Double,
    val customer_name: String,
    val customer_phone: String,
    val customer_email: String?,
    val ring_size: String?,
    val message: String,
    val status: String,
    val created_at: Long,
)
