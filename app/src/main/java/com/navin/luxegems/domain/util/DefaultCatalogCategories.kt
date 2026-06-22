package com.navin.luxegems.domain.util

import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.model.JewelryCategory

/**
 * Built-in catalog categories shown when Room/Firestore cache is empty
 * (e.g. first launch or offline before sync completes).
 */
object DefaultCatalogCategories {

    private val catalogTypes = listOf(
        JewelryCategoryType.RINGS,
        JewelryCategoryType.NECKLACES,
        JewelryCategoryType.EARRINGS,
        JewelryCategoryType.BRACELETS,
        JewelryCategoryType.BANGLES,
        JewelryCategoryType.PENDANTS,
        JewelryCategoryType.SETS,
        JewelryCategoryType.WEDDING_COLLECTION,
    )

    fun all(): List<JewelryCategory> = catalogTypes.mapIndexed { index, type ->
        JewelryCategory(
            id = type.id,
            name = type.displayName,
            iconUrl = "",
            displayOrder = index + 1,
            isWeddingCategory = type == JewelryCategoryType.WEDDING_COLLECTION,
        )
    }
}
