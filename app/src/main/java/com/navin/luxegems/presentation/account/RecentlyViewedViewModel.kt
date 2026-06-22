package com.navin.luxegems.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.usecase.products.GetRecentlyViewedUseCase
import com.navin.luxegems.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecentlyViewedUiState(
    val products: List<JewelryProduct> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class RecentlyViewedViewModel @Inject constructor(
    getRecentlyViewedUseCase: GetRecentlyViewedUseCase,
    private val getWishlistUseCase: GetWishlistUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecentlyViewedUiState())
    val uiState = _uiState.asStateFlow()

    val wishlistProductIds = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            getRecentlyViewedUseCase().collect { products ->
                _uiState.update { it.copy(products = products, isLoading = false) }
            }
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
