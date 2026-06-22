package com.navin.luxegems.data.remote.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.navin.luxegems.data.remote.dto.BannerDto
import com.navin.luxegems.data.remote.dto.CategoryDto
import com.navin.luxegems.data.remote.dto.EnquiryDto
import com.navin.luxegems.data.remote.dto.ProductDto

internal object FirestoreDocumentMapper {

    fun toProductDto(document: DocumentSnapshot): ProductDto? {
        if (!document.exists()) return null
        val id = document.id
        return ProductDto(
            id = id,
            name = document.getString("name").orEmpty(),
            brand = document.getString("brand").orEmpty(),
            categoryId = document.getString("categoryId")
                ?: document.getString("category_id").orEmpty(),
            categoryName = document.getString("categoryName")
                ?: document.getString("category_name").orEmpty(),
            price = document.getDouble("price") ?: 0.0,
            originalPrice = document.getDouble("originalPrice")
                ?: document.getDouble("original_price"),
            discountPercent = document.getLong("discountPercent")?.toInt()
                ?: document.getLong("discount_percent")?.toInt(),
            description = document.getString("description").orEmpty(),
            highlights = document.getStringList("highlights"),
            specifications = document.getStringMap("specifications"),
            images = document.getStringList("images"),
            thumbnailUrl = document.getString("thumbnailUrl")
                ?: document.getString("thumbnail_url").orEmpty(),
            metalType = document.getString("metalType")
                ?: document.getString("metal_type").orEmpty(),
            stoneType = document.getString("stoneType")
                ?: document.getString("stone_type").orEmpty(),
            stockStatus = document.getString("stockStatus")
                ?: document.getString("stock_status").orEmpty(),
            availableSizes = document.get("availableSizes") as? List<String>
                ?: document.get("available_sizes") as? List<String>,
            weight = document.getDouble("weight") ?: 0.0,
            isFeatured = document.getBoolean("isFeatured")
                ?: document.getBoolean("is_featured") ?: false,
            isNewArrival = document.getBoolean("isNewArrival")
                ?: document.getBoolean("is_new_arrival") ?: false,
            isBestSeller = document.getBoolean("isBestSeller")
                ?: document.getBoolean("is_best_seller") ?: false,
            isWeddingCollection = document.getBoolean("isWeddingCollection")
                ?: document.getBoolean("is_wedding_collection") ?: false,
            rating = document.getDouble("rating")?.toFloat() ?: 0f,
            reviewCount = document.getLong("reviewCount")?.toInt()
                ?: document.getLong("review_count")?.toInt() ?: 0,
            tags = document.getStringList("tags"),
            careInstructions = document.getString("careInstructions")
                ?: document.getString("care_instructions").orEmpty(),
            createdAt = document.readEpochMillis("createdAt", "created_at"),
            updatedAt = document.readEpochMillis("updatedAt", "updated_at"),
        )
    }

    fun toCategoryDto(document: DocumentSnapshot): CategoryDto? {
        if (!document.exists()) return null
        return CategoryDto(
            id = document.id,
            name = document.getString("name").orEmpty(),
            iconUrl = document.getString("iconUrl")
                ?: document.getString("icon_url").orEmpty(),
            bannerUrl = document.getString("bannerUrl")
                ?: document.getString("banner_url"),
            description = document.getString("description").orEmpty(),
            displayOrder = document.getLong("displayOrder")?.toInt()
                ?: document.getLong("display_order")?.toInt() ?: 0,
            productCount = document.getLong("productCount")?.toInt()
                ?: document.getLong("product_count")?.toInt() ?: 0,
            isWeddingCategory = document.getBoolean("isWeddingCategory")
                ?: document.getBoolean("is_wedding_category") ?: false,
        )
    }

    fun toBannerDto(document: DocumentSnapshot): BannerDto? {
        if (!document.exists()) return null
        return BannerDto(
            id = document.id,
            imageUrl = document.getString("imageUrl")
                ?: document.getString("image_url").orEmpty(),
            title = document.getString("title").orEmpty(),
            subtitle = document.getString("subtitle").orEmpty(),
            buttonText = document.getString("buttonText")
                ?: document.getString("button_text") ?: "Shop Now",
            linkType = document.getString("linkType")
                ?: document.getString("link_type").orEmpty(),
            linkId = document.getString("linkId")
                ?: document.getString("link_id"),
            displayOrder = document.getLong("displayOrder")?.toInt()
                ?: document.getLong("display_order")?.toInt() ?: 0,
        )
    }

    fun enquiryToMap(enquiry: EnquiryDto): Map<String, Any?> = mapOf(
        "productId" to enquiry.productId,
        "productName" to enquiry.productName,
        "productPrice" to enquiry.productPrice,
        "customerName" to enquiry.customerName,
        "customerPhone" to enquiry.customerPhone,
        "customerEmail" to enquiry.customerEmail,
        "ringSize" to enquiry.ringSize,
        "message" to enquiry.message,
        "status" to enquiry.status,
        "createdAt" to enquiry.createdAt,
    )

    private fun DocumentSnapshot.getStringList(field: String): List<String> {
        val value = get(field) ?: return emptyList()
        return when (value) {
            is List<*> -> value.filterIsInstance<String>()
            else -> emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.getStringMap(field: String): Map<String, String> {
        val value = get(field) ?: return emptyMap()
        return when (value) {
            is Map<*, *> -> value.entries.mapNotNull { (key, mapValue) ->
                val stringKey = key as? String ?: return@mapNotNull null
                val stringValue = mapValue?.toString() ?: return@mapNotNull null
                stringKey to stringValue
            }.toMap()
            else -> emptyMap()
        }
    }

    private fun DocumentSnapshot.readEpochMillis(vararg fields: String): Long {
        fields.forEach { field ->
            getLong(field)?.let { return it }
            (get(field) as? Timestamp)?.let { return it.toDate().time }
        }
        return 0L
    }
}
