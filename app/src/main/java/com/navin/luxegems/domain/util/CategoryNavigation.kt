package com.navin.luxegems.domain.util

import com.navin.luxegems.domain.enums.JewelryCategoryType

/**
 * Normalizes category route IDs from Home, Categories tab, banners, and Firestore.
 */
object CategoryNavigation {

    sealed class ProductSource {
        data object All : ProductSource()
        data object Women : ProductSource()
        data object WeddingCollection : ProductSource()
        data class ByCategoryId(val categoryId: String) : ProductSource()
    }

    fun normalizeCategoryId(raw: String): String = raw.trim().lowercase()

    fun resolveProductSource(categoryId: String): ProductSource {
        return when (normalizeCategoryId(categoryId)) {
            "", "all", "more" -> ProductSource.All
            "women" -> ProductSource.Women
            "wedding", "wedding_collection" -> ProductSource.WeddingCollection
            "men" -> ProductSource.ByCategoryId(JewelryCategoryType.MENS_JEWELRY.id)
            else -> ProductSource.ByCategoryId(normalizeCategoryId(categoryId))
        }
    }

    fun filterStoreCategoryId(categoryId: String): String {
        val normalized = normalizeCategoryId(categoryId)
        return when (normalized) {
            "", "women", "more" -> "all"
            else -> normalized
        }
    }

    fun isBroadListing(categoryId: String): Boolean =
        resolveProductSource(categoryId) is ProductSource.All ||
            resolveProductSource(categoryId) is ProductSource.Women
}
