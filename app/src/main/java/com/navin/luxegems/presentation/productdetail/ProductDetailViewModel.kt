package com.navin.luxegems.presentation.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navin.luxegems.data.local.dao.RecentlyViewedDao
import com.navin.luxegems.data.mapper.RecentlyViewedMapper
import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.usecase.products.GetProductByIdUseCase
import com.navin.luxegems.domain.usecase.products.GetProductsByCategoryUseCase
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import com.navin.luxegems.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.luxegems.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.luxegems.domain.util.ProductImageFallbacks
import com.navin.luxegems.navigation.Screen
import com.navin.luxegems.ui.util.PriceFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLEncoder
import javax.inject.Inject

enum class MetalSwatch(val displayLabel: String, val colorHex: Long) {
    YELLOW_GOLD("22K Yellow Gold", 0xFFFFD700),
    WHITE_GOLD("18K White Gold", 0xFFE8E8E8),
    ROSE_GOLD("Rose Gold", 0xFFC9956C),
    ;

    companion object {
        fun fromMetalType(metalType: MetalType): MetalSwatch = when (metalType) {
            MetalType.ROSE_GOLD -> ROSE_GOLD
            MetalType.WHITE_GOLD -> WHITE_GOLD
            else -> YELLOW_GOLD
        }
    }
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
    private val getWishlistUseCase: GetWishlistUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    private val recentlyViewedDao: RecentlyViewedDao,
) : ViewModel() {

    private val productId: String =
        savedStateHandle.get<String>(Screen.ProductDetail.PRODUCT_ID).orEmpty()

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState = _uiState.asStateFlow()

    private val _selectedMetalSwatch = MutableStateFlow(MetalSwatch.YELLOW_GOLD)
    val selectedMetalSwatch = _selectedMetalSwatch.asStateFlow()

    val wishlistProductIds = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var storeInfo: StoreInfo? = null

    init {
        loadProduct()
        observeWishlist()
        loadStoreInfo()
    }

    private fun loadStoreInfo() {
        viewModelScope.launch {
            storeInfo = runCatching { getStoreInfoUseCase().first() }.getOrNull()
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getProductByIdUseCase(productId).fold(
                onSuccess = { product ->
                    _selectedMetalSwatch.value = MetalSwatch.fromMetalType(product.metalType)
                    val defaultSize = product.availableSizes?.firstOrNull()
                    _uiState.update {
                        it.copy(
                            product = product,
                            selectedSize = defaultSize,
                            isLoading = false,
                        )
                    }
                    saveToRecentlyViewed()
                    loadRelatedProducts(product.categoryId, product.id)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Product not found")
                    }
                },
            )
        }
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            getWishlistUseCase().collect { items ->
                val inWishlist = items.any { it.productId == productId }
                _uiState.update { it.copy(isInWishlist = inWishlist) }
            }
        }
    }

    private fun loadRelatedProducts(categoryId: String, currentProductId: String) {
        viewModelScope.launch {
            getProductsByCategoryUseCase(categoryId).collect { products ->
                _uiState.update {
                    it.copy(
                        relatedProducts = products
                            .filter { product -> product.id != currentProductId }
                            .take(10),
                    )
                }
            }
        }
    }

    fun selectImage(index: Int) {
        val imageCount = _uiState.value.product?.galleryImages()?.size ?: return
        if (index in 0 until imageCount) {
            _uiState.update { it.copy(selectedImageIndex = index) }
        }
    }

    fun selectSize(size: String) {
        _uiState.update { it.copy(selectedSize = size) }
    }

    fun selectMetalSwatch(swatch: MetalSwatch) {
        _selectedMetalSwatch.value = swatch
    }

    fun toggleWishlist() {
        val product = _uiState.value.product ?: return
        toggleWishlistForProduct(product)
    }

    fun toggleWishlistForProduct(product: JewelryProduct) {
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

    fun saveToRecentlyViewed() {
        if (productId.isBlank()) return
        viewModelScope.launch {
            recentlyViewedDao.insert(RecentlyViewedMapper.toEntity(productId))
            recentlyViewedDao.pruneOld()
        }
    }

    fun prepareWhatsAppMessage(): String {
        val product = _uiState.value.product ?: return ""
        val store = storeInfo
        val sizeLine = _uiState.value.selectedSize?.let { "\nRing Size: $it" }.orEmpty()
        val metalLine = _selectedMetalSwatch.value.displayLabel
        return buildString {
            append("Hello ${store?.storeName ?: "LuxeGems"},\n")
            append("I would like to enquire about:\n")
            append("Product: ${product.name}\n")
            append("SKU: ${product.id}\n")
            append("Metal: $metalLine")
            append(sizeLine)
            append("\nPrice: ${PriceFormatter.format(product.price)}\n")
            append("Please share availability and details. Thank you!")
        }
    }

    fun prepareWhatsAppUri(): String {
        val number = storeInfo?.whatsappNumber?.filter { it.isDigit() }.orEmpty()
        val message = URLEncoder.encode(prepareWhatsAppMessage(), Charsets.UTF_8.name())
        return if (number.isNotBlank()) {
            "https://wa.me/$number?text=$message"
        } else {
            "https://wa.me/?text=$message"
        }
    }

    fun prepareCallUri(): String {
        val raw = storeInfo?.phoneNumber.orEmpty()
        val digits = raw.filter { it.isDigit() || it == '+' }
        return "tel:$digits"
    }

    fun storeWhatsAppNumber(): String = storeInfo?.whatsappNumber.orEmpty()

    fun buildShareText(): String {
        val product = _uiState.value.product ?: return ""
        return "${product.name} — ${PriceFormatter.format(product.price)} at LuxeGems"
    }

    fun buildContactActions(): ProductDetailContactActions =
        ProductDetailContactActions(
            whatsAppMessage = prepareWhatsAppMessage(),
            whatsAppUri = prepareWhatsAppUri(),
            callUri = prepareCallUri(),
        )

    fun isRingCategory(): Boolean {
        val product = _uiState.value.product ?: return false
        return product.categoryId.equals(JewelryCategoryType.RINGS.id, ignoreCase = true)
    }

    fun ringSizes(): List<String> {
        val product = _uiState.value.product ?: return DEFAULT_RING_SIZES
        return product.availableSizes?.takeIf { it.isNotEmpty() } ?: DEFAULT_RING_SIZES
    }

    companion object {
        private val DEFAULT_RING_SIZES = listOf("5", "6", "7", "8", "9", "10", "11", "12")
    }
}

fun JewelryProduct.galleryImages(): List<String> =
    ProductImageFallbacks.resolveGallery(thumbnailUrl, images, categoryId)

fun JewelryProduct.specificationRows(): List<Pair<String, String>> {
    val rows = mutableListOf<Pair<String, String>>()
    rows += "Metal" to metalType.displayName
    rows += "Weight" to "${weight} grams"
    rows += "Stone" to stoneType.displayName
    specifications.forEach { (key, value) ->
        if (rows.none { it.first.equals(key, ignoreCase = true) }) {
            rows += key to value
        }
    }
    if (rows.none { it.first.equals("Purity", ignoreCase = true) }) {
        rows += "Purity" to "916 Hallmark"
    }
    if (rows.none { it.first.equals("Occasion", ignoreCase = true) }) {
        rows += "Occasion" to tags.take(2).joinToString(", ").ifBlank { "All Occasions" }
    }
    return rows
}

fun JewelryProduct.displayHighlights(): List<String> {
    if (highlights.isNotEmpty()) return highlights
    return listOf(
        "BIS Hallmark Certified",
        "Free shipping above ₹5,000",
        "30-day easy returns",
        "Comes in premium gift box",
    )
}
