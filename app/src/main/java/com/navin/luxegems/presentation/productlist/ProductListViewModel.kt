package com.navin.luxegems.presentation.productlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.repository.ProductRepository
import com.navin.luxegems.data.sync.CatalogSampleSeeder
import com.navin.luxegems.domain.usecase.products.FilterAndSortProductsUseCase
import com.navin.luxegems.domain.usecase.products.GetProductsByCategoryUseCase
import com.navin.luxegems.domain.usecase.products.RefreshCatalogUseCase
import com.navin.luxegems.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.luxegems.domain.util.CategoryNavigation
import com.navin.luxegems.navigation.Screen
import com.navin.luxegems.navigation.decodeRouteArg
import com.navin.luxegems.presentation.filter.FilterNavigationStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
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
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val productRepository: ProductRepository,
    private val filterAndSortProductsUseCase: FilterAndSortProductsUseCase,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
    private val filterNavigationStore: FilterNavigationStore,
    private val catalogSampleSeeder: CatalogSampleSeeder,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val categoryId: String =
        savedStateHandle.get<String>(Screen.CategoryProducts.CATEGORY_ID).orEmpty()
    private val categoryName: String =
        savedStateHandle.get<String>(Screen.CategoryProducts.CATEGORY_NAME)
            .orEmpty()
            .decodeRouteArg()

    private val productSource = CategoryNavigation.resolveProductSource(categoryId)

    private val _filterState = MutableStateFlow(buildInitialFilter())
    private val _viewType = MutableStateFlow(ViewType.GRID)
    private val _isRefreshing = MutableStateFlow(false)
    private val _refreshError = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(ProductListUiState(categoryName = categoryName))
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .catch { emit(emptySet()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        observeProducts()
        refreshIfNeeded()
    }

    fun onScreenVisible() {
        val stagedCategoryId = CategoryNavigation.filterStoreCategoryId(categoryId)
        filterNavigationStore.consumeAppliedFilterFor(stagedCategoryId)?.let { applied ->
            _filterState.value = mergeFilterForRoute(applied)
        }
    }

    private fun buildInitialFilter(): FilterState = FilterState()

    private fun mergeFilterForRoute(applied: FilterState): FilterState {
        if (CategoryNavigation.isBroadListing(categoryId)) {
            return applied
        }
        val routeCategory = when (val source = productSource) {
            is CategoryNavigation.ProductSource.ByCategoryId -> source.categoryId
            is CategoryNavigation.ProductSource.WeddingCollection -> return applied.copy(
                selectedCategories = emptySet(),
            )
            else -> return applied
        }
        return applied.copy(selectedCategories = setOf(routeCategory))
    }

    private fun productsFlowForRoute(): Flow<List<JewelryProduct>> = when (val source = productSource) {
        CategoryNavigation.ProductSource.All ->
            productRepository.observeAllProducts()
        CategoryNavigation.ProductSource.Women ->
            productRepository.observeAllProducts()
        CategoryNavigation.ProductSource.WeddingCollection ->
            productRepository.observeWeddingCollection()
        is CategoryNavigation.ProductSource.ByCategoryId ->
            getProductsByCategoryUseCase(source.categoryId)
    }

    private fun scopeProducts(products: List<JewelryProduct>): List<JewelryProduct> =
        when (productSource) {
            CategoryNavigation.ProductSource.Women ->
                products.filter { it.categoryId != "mens_jewelry" }
            else -> products
        }

    private fun observeProducts() {
        viewModelScope.launch {
            combine(
                productsFlowForRoute().onStart { emit(emptyList()) },
                _filterState,
                _viewType,
                _isRefreshing,
                _refreshError,
            ) { products, filter, viewType, isRefreshing, refreshError ->
                val scopedProducts = scopeProducts(products)
                val display = filterAndSortProductsUseCase(scopedProducts, filter)
                ProductListUiState(
                    categoryName = categoryName.ifBlank { "All Jewelry" },
                    allProducts = scopedProducts,
                    displayProducts = display,
                    filterState = filter,
                    activeFilterCount = filter.activeFilterCount,
                    isLoading = false,
                    isRefreshing = isRefreshing,
                    refreshError = refreshError,
                    viewType = viewType,
                )
            }
                .onStart {
                    emit(ProductListUiState(categoryName = categoryName, isLoading = true))
                }
                .catch { error ->
                    emit(
                        ProductListUiState(
                            categoryName = categoryName,
                            isLoading = false,
                            error = error.message,
                        ),
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun refreshIfNeeded() {
        viewModelScope.launch {
            var current = productsFlowForRoute().first()
            if (current.isEmpty()) {
                _isRefreshing.value = true
                refreshCatalogUseCase()
                catalogSampleSeeder.seedIfEmpty()
                current = productsFlowForRoute().first()
                _isRefreshing.value = false
            }
        }
    }

    fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _refreshError.value = null
            val result = refreshCatalogUseCase()
            _isRefreshing.value = false
            result.exceptionOrNull()?.let {
                _refreshError.value = "Unable to refresh. Showing saved products."
            }
        }
    }

    fun clearRefreshError() {
        _refreshError.value = null
    }

    fun setSortOption(sortOption: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sortOption)
    }

    fun setQuickMetalFilter(metalTypes: Set<com.navin.luxegems.domain.enums.MetalType>) {
        _filterState.value = _filterState.value.copy(selectedMetalTypes = metalTypes)
    }

    fun toggleViewType() {
        _viewType.value = if (_viewType.value == ViewType.GRID) ViewType.LIST else ViewType.GRID
    }

    fun stageFilterNavigation() {
        val state = _uiState.value
        filterNavigationStore.stageForFilter(
            filter = state.filterState,
            categoryId = CategoryNavigation.filterStoreCategoryId(categoryId),
            products = state.allProducts,
        )
    }

    fun toggleWishlist(product: JewelryProduct) {
        viewModelScope.launch {
            if (product.id in wishlistProductIds.value) {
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
