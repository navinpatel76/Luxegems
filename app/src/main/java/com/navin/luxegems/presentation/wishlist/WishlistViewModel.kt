package com.navin.luxegems.presentation.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.luxegems.presentation.enquiry.EnquiryPrefillStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val getWishlistUseCase: GetWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    private val prefillStore: EnquiryPrefillStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeWishlist()
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            getWishlistUseCase()
                .onStart { _uiState.update { it.copy(isLoading = true) } }
                .catch { _uiState.update { it.copy(isLoading = false) } }
                .collect { items ->
                    _uiState.update { state ->
                        val quantities = items.associate { item ->
                            item.productId to (state.quantities[item.productId] ?: 1)
                        }
                        state.copy(
                            items = items,
                            quantities = quantities,
                            isLoading = false,
                        )
                    }
                }
        }
    }

    fun toggleEditMode() {
        _uiState.update { it.copy(isEditMode = !it.isEditMode) }
    }

    fun updatePromoCode(code: String) {
        _uiState.update { it.copy(promoCode = code.uppercase(), promoApplied = false) }
    }

    fun applyPromoCode() {
        val code = _uiState.value.promoCode.trim()
        if (code.equals("LUXE10", ignoreCase = true)) {
            _uiState.update { it.copy(promoApplied = true, promoDiscountPercent = 10) }
        } else if (code.equals("GOLD5", ignoreCase = true)) {
            _uiState.update { it.copy(promoApplied = true, promoDiscountPercent = 5) }
        }
    }

    fun incrementQuantity(productId: String) {
        _uiState.update { state ->
            val current = state.quantities[productId] ?: 1
            state.copy(quantities = state.quantities + (productId to (current + 1).coerceAtMost(99)))
        }
    }

    fun decrementQuantity(productId: String) {
        _uiState.update { state ->
            val current = state.quantities[productId] ?: 1
            if (current <= 1) return@update state
            state.copy(quantities = state.quantities + (productId to current - 1))
        }
    }

    fun removeItem(productId: String) {
        viewModelScope.launch {
            removeFromWishlistUseCase(productId)
            _uiState.update { state ->
                state.copy(quantities = state.quantities - productId)
            }
        }
    }

    fun firstProductIdForEnquiry(): String? = _uiState.value.items.firstOrNull()?.productId

    private fun wishlistSummaryForEnquiry(): String {
        val items = _uiState.value.items
        if (items.isEmpty()) return ""
        return buildString {
            appendLine("Wishlist enquiry for ${items.size} item(s):")
            items.forEach { item ->
                val qty = _uiState.value.quantities[item.productId] ?: 1
                appendLine("• ${item.productName} x$qty")
            }
        }.trim()
    }

    fun prepareEnquiryNavigation(): String? {
        val productId = firstProductIdForEnquiry() ?: return null
        prefillStore.prefilledMessage = wishlistSummaryForEnquiry()
        return productId
    }
}
