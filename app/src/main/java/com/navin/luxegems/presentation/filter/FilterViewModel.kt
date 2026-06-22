package com.navin.luxegems.presentation.filter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.enums.StoneType
import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.usecase.products.FilterAndSortProductsUseCase
import com.navin.luxegems.domain.util.CategoryNavigation
import com.navin.luxegems.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class FilterUiState(
    val filterState: FilterState = FilterState(),
    val availableBrands: List<String> = emptyList(),
    val matchingItemCount: Int = 0,
)

@HiltViewModel
class FilterViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val filterNavigationStore: FilterNavigationStore,
    private val filterAndSortProductsUseCase: FilterAndSortProductsUseCase,
) : ViewModel() {

    private val routeCategoryId: String =
        savedStateHandle.get<String>(Screen.Filter.CATEGORY_ID).orEmpty()

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    init {
        val initial = filterNavigationStore.filterState.let { filter ->
            val normalized = CategoryNavigation.normalizeCategoryId(routeCategoryId)
            if (normalized.isNotBlank() &&
                normalized != "all" &&
                normalized != "wedding" &&
                normalized != "wedding_collection" &&
                filter.selectedCategories.isEmpty()
            ) {
                filter.copy(selectedCategories = setOf(normalized))
            } else {
                filter
            }
        }
        val brands = filterNavigationStore.allProducts
            .map { it.brand }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        _uiState.value = FilterUiState(
            filterState = initial,
            availableBrands = brands,
            matchingItemCount = countMatches(initial),
        )
    }

    fun updateFilter(transform: (FilterState) -> FilterState) {
        _uiState.update { current ->
            val updated = transform(current.filterState)
            current.copy(
                filterState = updated,
                matchingItemCount = countMatches(updated),
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            val normalized = CategoryNavigation.normalizeCategoryId(routeCategoryId)
            val reset = when (normalized) {
                "", "all", "wedding", "wedding_collection" -> FilterState()
                else -> FilterState(selectedCategories = setOf(normalized))
            }
            it.copy(
                filterState = reset,
                matchingItemCount = countMatches(reset),
            )
        }
    }

    fun applyFilters(onApplied: () -> Unit) {
        filterNavigationStore.commitFilter(_uiState.value.filterState)
        onApplied()
    }

    private fun countMatches(filter: FilterState): Int =
        filterAndSortProductsUseCase(filterNavigationStore.allProducts, filter).size

    companion object {
        val filterCategories = listOf(
            FilterCategoryChip(JewelryCategoryType.RINGS.id, "Rings", "💍"),
            FilterCategoryChip(JewelryCategoryType.NECKLACES.id, "Necklaces", "📿"),
            FilterCategoryChip(JewelryCategoryType.EARRINGS.id, "Earrings", "💋"),
            FilterCategoryChip(JewelryCategoryType.BANGLES.id, "Bangles", "⌚"),
            FilterCategoryChip(JewelryCategoryType.PENDANTS.id, "Pendants", "🔮"),
            FilterCategoryChip(JewelryCategoryType.SETS.id, "Sets", "🎀"),
        )

        val sortOptions = listOf(
            SortOption.POPULAR,
            SortOption.NEWEST,
            SortOption.PRICE_LOW_HIGH,
            SortOption.PRICE_HIGH_LOW,
        )

        val metalOptions = listOf(
            MetalType.GOLD_22K,
            MetalType.GOLD_18K,
            MetalType.SILVER_925,
            MetalType.PLATINUM,
            MetalType.ROSE_GOLD,
            MetalType.WHITE_GOLD,
        )

        val stoneOptions = listOf(
            StoneType.DIAMOND,
            StoneType.RUBY,
            StoneType.EMERALD,
            StoneType.SAPPHIRE,
            StoneType.PEARL,
            StoneType.NO_STONE,
        )

        val ratingOptions = listOf(
            1f to "⭐ & Up",
            2f to "⭐⭐ & Up",
            3f to "⭐⭐⭐ & Up",
            4f to "⭐⭐⭐⭐ & Up",
        )
    }
}

data class FilterCategoryChip(
    val id: String,
    val label: String,
    val emoji: String,
)
