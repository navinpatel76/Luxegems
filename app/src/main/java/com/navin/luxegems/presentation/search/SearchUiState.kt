package com.navin.luxegems.presentation.search

import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.model.JewelryProduct

data class SearchCategoryItem(
    val id: String,
    val name: String,
    val emoji: String,
)

data class SearchUiState(
    val query: String = "",
    val results: List<JewelryProduct> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val allProductsLoaded: Boolean = false,
) {
    val hasQuery: Boolean get() = query.isNotBlank()
    val resultCount: Int get() = results.size
    val similarSuggestions: List<String>
        get() = if (hasQuery && results.isEmpty()) suggestSimilarTerms(query) else emptyList()

    val browseCategories: List<SearchCategoryItem> = listOf(
        SearchCategoryItem(JewelryCategoryType.RINGS.id, "Rings", "💍"),
        SearchCategoryItem(JewelryCategoryType.NECKLACES.id, "Necklaces", "📿"),
        SearchCategoryItem(JewelryCategoryType.EARRINGS.id, "Earrings", "✨"),
        SearchCategoryItem(JewelryCategoryType.BANGLES.id, "Bangles", "⭕"),
        SearchCategoryItem(JewelryCategoryType.SETS.id, "Sets", "🎁"),
        SearchCategoryItem(JewelryCategoryType.WEDDING_COLLECTION.id, "Wedding", "👰"),
    )
}
