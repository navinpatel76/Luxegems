package com.navin.luxegems.presentation.home

import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.repository.ProductRepository
import com.navin.luxegems.domain.repository.StoreRepository
import com.navin.luxegems.domain.usecase.category.GetCategoriesUseCase
import com.navin.luxegems.domain.usecase.products.GetBestSellersUseCase
import com.navin.luxegems.domain.usecase.products.GetFeaturedProductsUseCase
import com.navin.luxegems.domain.usecase.products.GetNewArrivalsUseCase
import com.navin.luxegems.domain.usecase.products.GetWeddingCollectionUseCase
import com.navin.luxegems.domain.usecase.products.RefreshCatalogUseCase
import com.navin.luxegems.domain.usecase.store.GetBannersUseCase
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import com.navin.luxegems.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistCountUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.luxegems.presentation.filter.FilterNavigationStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getBannersUseCase: GetBannersUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getFeaturedProductsUseCase: GetFeaturedProductsUseCase,
    private val getNewArrivalsUseCase: GetNewArrivalsUseCase,
    private val getBestSellersUseCase: GetBestSellersUseCase,
    private val getWeddingCollectionUseCase: GetWeddingCollectionUseCase,
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val storeRepository: StoreRepository,
    private val productRepository: ProductRepository,
    private val filterNavigationStore: FilterNavigationStore,
    private val getWishlistUseCase: GetWishlistUseCase,
    private val getWishlistCountUseCase: GetWishlistCountUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    private val firebaseAnalytics: FirebaseAnalytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val wishlistCount: StateFlow<Int> = getWishlistCountUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .catch { emit(emptySet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        logScreenView()
        observeHomeData()
    }

    private fun logScreenView() {
        firebaseAnalytics.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, "home")
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "HomeScreen")
            },
        )
    }

    private fun observeHomeData() {
        viewModelScope.launch {
            combine(
                combine(
                    getBannersUseCase(),
                    getCategoriesUseCase(),
                    getFeaturedProductsUseCase(),
                ) { banners, categories, featured ->
                    Triple(banners, categories, featured)
                },
                combine(
                    getNewArrivalsUseCase(),
                    getBestSellersUseCase(),
                    getWeddingCollectionUseCase(),
                ) { newArrivals, bestSellers, wedding ->
                    Triple(newArrivals, bestSellers, wedding)
                },
                getStoreInfoUseCase(),
                _isRefreshing,
                _error,
            ) { catalogA, catalogB, storeInfo, isRefreshing, error ->
                val (banners, categories, featured) = catalogA
                val (newArrivals, bestSellers, wedding) = catalogB
                HomeUiState(
                    banners = banners,
                    categories = categories,
                    featuredProducts = featured,
                    newArrivals = newArrivals,
                    bestSellers = bestSellers,
                    weddingCollection = wedding,
                    storeInfo = storeInfo,
                    isLoading = false,
                    isRefreshing = isRefreshing,
                    error = error,
                )
            }
                .onStart { emit(HomeUiState(isLoading = true)) }
                .catch { error ->
                    emit(
                        HomeUiState(
                            isLoading = false,
                            error = error.message ?: "Unable to load catalog",
                        ),
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _error.value = null
            val catalogResult = refreshCatalogUseCase()
            storeRepository.refreshStoreInfo()
            _isRefreshing.value = false
            _error.value = catalogResult.exceptionOrNull()?.let {
                "Unable to refresh. Showing your saved catalog."
            }
        }
    }

    fun stageFilterNavigation(onReady: () -> Unit) {
        viewModelScope.launch {
            val products = runCatching {
                productRepository.observeAllProducts().first()
            }.getOrDefault(emptyList())
            filterNavigationStore.stageForFilter(
                filter = FilterState(),
                categoryId = "all",
                products = products,
            )
            onReady()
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

    fun clearError() {
        _error.value = null
    }
}
