package com.navin.luxegems.presentation.categories

import com.navin.luxegems.domain.enums.JewelryCategoryType

object CategoryImageFallbacks {
    fun imageFor(categoryId: String): String = when (categoryId) {
        JewelryCategoryType.RINGS.id ->
            "https://images.unsplash.com/photo-1603561596112-0a1327577fb4?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.NECKLACES.id ->
            "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.EARRINGS.id ->
            "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.BANGLES.id ->
            "https://images.unsplash.com/photo-1611591437281-460bfbe5250a?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.PENDANTS.id ->
            "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.BRACELETS.id ->
            "https://images.unsplash.com/photo-1573408301185-9146fe634ad0?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.SETS.id ->
            "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.WEDDING_COLLECTION.id ->
            "https://images.unsplash.com/photo-1605100804763-247fc67b3557?auto=format&fit=crop&w=800&q=80"
        JewelryCategoryType.MENS_JEWELRY.id ->
            "https://images.unsplash.com/photo-1523170335258-f5ed11844cfe?auto=format&fit=crop&w=800&q=80"
        else ->
            "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?auto=format&fit=crop&w=800&q=80"
    }
}
