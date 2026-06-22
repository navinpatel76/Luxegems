package com.navin.luxegems.presentation.productdetail

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.components.ImageGalleryViewer
import com.navin.luxegems.ui.components.JewelryProductCard
import com.navin.luxegems.ui.components.LuxeFilledButton
import com.navin.luxegems.ui.components.LuxeOutlinedButton
import com.navin.luxegems.ui.components.LuxeFilterChip
import com.navin.luxegems.ui.components.LuxeProductImage
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.ChampagneLight
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.HeartColor
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.LuxeShapes
import com.navin.luxegems.ui.theme.PriceColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.StarGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.LuxeIntents
import com.navin.luxegems.ui.util.PriceFormatter

@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onEnquire: (productId: String) -> Unit,
    onRelatedProductClick: (productId: String) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedMetal by viewModel.selectedMetalSwatch.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showGallery by remember { mutableStateOf(false) }

    if (showGallery) {
        uiState.product?.galleryImages()?.let { images ->
            ImageGalleryViewer(
                images = images,
                initialIndex = uiState.selectedImageIndex,
                onDismiss = { showGallery = false },
            )
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            ProductDetailTopBar(
                isInWishlist = uiState.isInWishlist,
                onBack = onBack,
                onShare = {
                    val shareText = viewModel.buildShareText()
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            },
                            "Share product",
                        ),
                    )
                },
                onWishlistToggle = viewModel::toggleWishlist,
            )
        },
        bottomBar = {
            uiState.product?.let { product ->
                StickyActionBar(
                    isInWishlist = uiState.isInWishlist,
                    onWishlistClick = viewModel::toggleWishlist,
                    onEnquireClick = { onEnquire(product.id) },
                )
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = RoseGold)
                }
            }
            uiState.product == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.error ?: "Product unavailable",
                        fontFamily = DMSans,
                        color = WarmGray,
                    )
                }
            }
            else -> {
                val product = uiState.product!!
                val images = product.galleryImages()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    item {
                        ProductImageSection(
                            images = images,
                            selectedIndex = uiState.selectedImageIndex,
                            onThumbnailClick = viewModel::selectImage,
                            onMainImageClick = { showGallery = true },
                        )
                    }

                    item {
                        ProductInfoSection(product = product)
                    }

                    item {
                        MetalTypeSelector(
                            selectedSwatch = selectedMetal,
                            productMetalLabel = product.metalType.displayName,
                            onSwatchSelected = viewModel::selectMetalSwatch,
                        )
                    }

                    if (viewModel.isRingCategory()) {
                        item {
                            RingSizeSelector(
                                sizes = viewModel.ringSizes(),
                                selectedSize = uiState.selectedSize,
                                onSizeSelected = viewModel::selectSize,
                            )
                        }
                    }

                    item {
                        DetailTrustBadgesRow(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        )
                    }

                    item {
                        ProductHighlightsSection(
                            highlights = product.displayHighlights(),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        SpecificationsSection(
                            rows = product.specificationRows(),
                            modifier = Modifier.padding(16.dp),
                        )
                    }

                    item {
                        ContactOptionsSection(
                            onCallClick = {
                                LuxeIntents.dialPhone(context, viewModel.prepareCallUri().removePrefix("tel:"))
                            },
                            onWhatsAppClick = {
                                LuxeIntents.openWhatsApp(
                                    context = context,
                                    number = viewModel.storeWhatsAppNumber(),
                                    message = viewModel.prepareWhatsAppMessage(),
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        RelatedProductsSection(
                            products = uiState.relatedProducts,
                            wishlistIds = wishlistIds,
                            onProductClick = onRelatedProductClick,
                            onWishlistToggle = viewModel::toggleWishlistForProduct,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailTopBar(
    isInWishlist: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onWishlistToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
            )
        }
        Text(
            text = "LuxeGems",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = RoseGold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onShare) {
            Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White)
        }
        IconButton(onClick = onWishlistToggle) {
            Icon(
                imageVector = if (isInWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Wishlist",
                tint = if (isInWishlist) HeartColor else Color.White,
            )
        }
    }
}

@Composable
private fun ProductImageSection(
    images: List<String>,
    selectedIndex: Int,
    onThumbnailClick: (Int) -> Unit,
    onMainImageClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .background(ChampagneLight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .width(72.dp)
                .fillMaxHeight()
                .padding(start = 8.dp, top = 16.dp, bottom = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            images.forEachIndexed { index, url ->
                val selected = index == selectedIndex
                LuxeProductImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 60.dp, height = 72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) RoseGold else WarmGray.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { onThumbnailClick(index) },
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onMainImageClick),
        ) {
            LuxeProductImage(
                model = images.getOrElse(selectedIndex) { images.first() },
                contentDescription = "Product image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Text(
                text = "${selectedIndex + 1}/${images.size.coerceAtLeast(1)}",
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ProductInfoSection(product: JewelryProduct) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
    ) {
        Text(
            text = product.brand.ifBlank { product.categoryName },
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = WarmGray,
        )
        Text(
            text = product.name,
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color = DeepNavy,
            lineHeight = 34.sp,
            modifier = Modifier.padding(top = 4.dp),
        )

        Row(
            modifier = Modifier.padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = PriceFormatter.format(product.price),
                fontFamily = DMSans,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = PriceColor,
            )
            product.originalPrice?.takeIf { it > product.price }?.let { original ->
                Text(
                    text = PriceFormatter.format(original),
                    fontFamily = DMSans,
                    fontSize = 16.sp,
                    color = WarmGray,
                    textDecoration = TextDecoration.LineThrough,
                )
                product.effectiveDiscountPercent?.let { discount ->
                    Text(
                        text = "$discount% OFF",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = RoseGold,
                    )
                }
            }
        }

        if (product.rating > 0f) {
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "⭐", fontSize = 16.sp, color = StarGold)
                Text(
                    text = "%.1f".format(product.rating),
                    fontFamily = DMSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = CharcoalDark,
                    modifier = Modifier.padding(start = 4.dp),
                )
                Text(
                    text = " (${product.reviewCount} reviews)",
                    fontFamily = DMSans,
                    fontSize = 13.sp,
                    color = WarmGray,
                )
            }
        }
    }
}

@Composable
private fun MetalTypeSelector(
    selectedSwatch: MetalSwatch,
    productMetalLabel: String,
    onSwatchSelected: (MetalSwatch) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = "Metal: ${selectedSwatch.displayLabel}",
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = CharcoalDark,
        )
        Text(
            text = "Listed as $productMetalLabel",
            fontFamily = DMSans,
            fontSize = 11.sp,
            color = WarmGray,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MetalSwatch.entries.forEach { swatch ->
                val selected = swatch == selectedSwatch
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) RoseGold else WarmGray.copy(alpha = 0.3f),
                            shape = CircleShape,
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color(swatch.colorHex))
                        .clickable { onSwatchSelected(swatch) },
                )
            }
        }
    }
}

@Composable
private fun RingSizeSelector(
    sizes: List<String>,
    selectedSize: String?,
    onSizeSelected: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ring Size",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = CharcoalDark,
            )
            Text(
                text = "Size Guide →",
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = RoseGold,
            )
        }
        Row(
            modifier = Modifier
                .padding(top = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sizes.forEach { size ->
                LuxeFilterChip(
                    label = size,
                    selected = size == selectedSize,
                    onClick = { onSizeSelected(size) },
                )
            }
        }
    }
}

@Composable
private fun DetailTrustBadgesRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ChampagneLight)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        TrustBadge("💎", "Hallmark\nCertified")
        TrustBadge("🔄", "Easy Returns\n30 Days")
        TrustBadge("🔒", "Secure\nEnquiry")
    }
}

@Composable
private fun TrustBadge(emoji: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, fontSize = 20.sp)
        Text(
            text = label,
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = DeepNavy.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
            lineHeight = 13.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun StickyActionBar(
    isInWishlist: Boolean,
    onWishlistClick: () -> Unit,
    onEnquireClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LuxeOutlinedButton(
            text = if (isInWishlist) "In Wishlist" else "Add to Wishlist",
            onClick = onWishlistClick,
            modifier = Modifier.weight(1f),
        )
        LuxeFilledButton(
            text = "Enquire Now",
            onClick = onEnquireClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ProductHighlightsSection(
    highlights: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Product Highlights",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = DeepNavy,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        highlights.forEach { highlight ->
            Text(
                text = "✓ $highlight",
                fontFamily = DMSans,
                fontSize = 14.sp,
                color = CharcoalDark,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SpecificationsSection(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Specifications",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = DeepNavy,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        rows.forEachIndexed { index, (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (index % 2 == 0) ChampagneLight else Color.White,
                        RoundedCornerShape(0.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = label,
                    fontFamily = DMSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = WarmGray,
                    modifier = Modifier.weight(0.4f),
                )
                Text(
                    text = value,
                    fontFamily = DMSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = CharcoalDark,
                    modifier = Modifier.weight(0.6f),
                    textAlign = TextAlign.End,
                )
            }
            if (index < rows.lastIndex) {
                HorizontalDivider(color = WarmGray.copy(alpha = 0.12f))
            }
        }
    }
}

@Composable
private fun ContactOptionsSection(
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LuxeOutlinedButton(
            text = "Call to Order",
            onClick = onCallClick,
        )
        LuxeOutlinedButton(
            text = "WhatsApp",
            onClick = onWhatsAppClick,
        )
    }
}

@Composable
private fun RelatedProductsSection(
    products: List<JewelryProduct>,
    wishlistIds: Set<String>,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (JewelryProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (products.isEmpty()) return

    Column(modifier = modifier) {
        Text(
            text = "You May Also Like",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = DeepNavy,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(products, key = { it.id }) { product ->
                JewelryProductCard(
                    product = product,
                    isWishlisted = product.id in wishlistIds,
                    onWishlistClick = { onWishlistToggle(product) },
                    onClick = { onProductClick(product.id) },
                )
            }
        }
    }
}
