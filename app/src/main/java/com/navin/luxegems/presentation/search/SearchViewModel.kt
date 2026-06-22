package com.navin.luxegems.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.data.local.preferences.SearchHistoryPreferences
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.repository.ProductRepository
import com.navin.luxegems.domain.usecase.products.SearchProductsUseCase
import com.navin.luxegems.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val searchHistoryPreferences: SearchHistoryPreferences,
    private val getWishlistUseCase: GetWishlistUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _allProducts = MutableStateFlow<List<JewelryProduct>>(emptyList())
    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    val wishlistProductIds = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val uiState = combine(
        _query,
        _allProducts,
        _recentSearches,
        _isLoading,
    ) { query, products, recent, loading ->
        val results = if (query.isBlank()) {
            emptyList()
        } else {
            searchProductsUseCase.invokeLocal(products, query)
        }
        SearchUiState(
            query = query,
            results = results,
            recentSearches = recent,
            isLoading = loading,
            allProductsLoaded = products.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    init {
        observeCatalog()
        observeRecentSearches()
    }

    private fun observeCatalog() {
        viewModelScope.launch {
            productRepository.observeAllProducts().collect { products ->
                _allProducts.value = products
                _isLoading.value = false
            }
        }
    }

    private fun observeRecentSearches() {
        viewModelScope.launch {
            searchHistoryPreferences.observeRecentSearches().collect { recent ->
                _recentSearches.value = recent
            }
        }
    }

    fun updateQuery(value: String) {
        _query.value = value
    }

    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        _query.value = trimmed
        viewModelScope.launch {
            searchHistoryPreferences.addSearch(trimmed)
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            searchHistoryPreferences.removeSearch(query)
        }
    }

    fun toggleWishlist(product: JewelryProduct) {
        viewModelScope.launch {
            val isWishlisted = product.id in wishlistProductIds.value
            if (isWishlisted) {
                removeFromWishlistUseCase(product.id)
            } else {
                addToWishlistUseCase(
                    WishlistItem(
                        productId = product.id,
                        productName = product.name,
                        thumbnailUrl = product.thumbnailUrl,
                        price = product.price,
                        metalType = product.metalType.displayName,
                        stoneType = product.stoneType.displayName,
                    ),
                )
            }
        }
    }
}
