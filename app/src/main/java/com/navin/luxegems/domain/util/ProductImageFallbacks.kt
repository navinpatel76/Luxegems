package com.navin.luxegems.domain.util

import com.navin.luxegems.domain.enums.JewelryCategoryType

object ProductImageFallbacks {

    fun forCategory(categoryId: String): String = when (categoryId.lowercase()) {
        JewelryCategoryType.RINGS.id ->
            "https://images.unsplash.com/photo-1605100804763-247f67b3557e?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.NECKLACES.id ->
            "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.EARRINGS.id ->
            "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.BRACELETS.id ->
            "https://images.unsplash.com/photo-1573408301185-9146fe634ad0?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.BANGLES.id ->
            "https://images.unsplash.com/photo-1602751584552-8bbf9502055c?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.PENDANTS.id ->
            "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.SETS.id ->
            "https://images.unsplash.com/photo-1605100804763-247f67b3557e?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.WEDDING_COLLECTION.id, "wedding" ->
            "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?auto=format&fit=crop&w=800&q=80"
        else ->
            "https://images.unsplash.com/photo-1603561596112-0a1327577fb4?auto=format&fit=crop&w=800&q=80"
    }

    fun resolve(thumbnailUrl: String, images: List<String>, categoryId: String): String =
        thumbnailUrl.takeIf { it.isNotBlank() }
            ?: images.firstOrNull { it.isNotBlank() }
            ?: forCategory(categoryId)

    fun resolveGallery(thumbnailUrl: String, images: List<String>, categoryId: String): List<String> {
        val gallery = images.filter { it.isNotBlank() }
        if (gallery.isNotEmpty()) return gallery
        return listOf(resolve(thumbnailUrl, emptyList(), categoryId))
    }
}
