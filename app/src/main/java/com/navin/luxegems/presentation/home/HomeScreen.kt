package com.navin.luxegems.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.navin.luxegems.domain.enums.JewelryCategoryType
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.components.BannerCarousel
import com.navin.luxegems.ui.components.JewelryProductCard
import com.navin.luxegems.ui.components.LuxePrimaryButton
import com.navin.luxegems.ui.components.NetworkErrorBanner
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.ChampagneLight
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Man
import androidx.compose.material.icons.outlined.Woman

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToFilter: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToCategory: (categoryId: String, categoryName: String) -> Unit,
    onNavigateToProduct: (productId: String) -> Unit,
    onMenuClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistCount by viewModel.wishlistCount.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = uiState.isRefreshing)

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TopBarBg)
                    .statusBarsPadding(),
            ) {
                HomeTopBar(
                    wishlistCount = wishlistCount,
                    onMenuClick = onMenuClick,
                    onWishlistClick = onNavigateToWishlist,
                )
                HomeSearchBar(
                    onSearchClick = onNavigateToSearch,
                    onFilterClick = {
                        viewModel.stageFilterNavigation(onNavigateToFilter)
                    },
                )
            }
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = RoseGold)
            }
            return@Scaffold
        }

        val isOfflineEmpty = uiState.bestSellers.isEmpty() &&
            uiState.newArrivals.isEmpty() &&
            uiState.featuredProducts.isEmpty() &&
            uiState.error != null

        if (isOfflineEmpty) {
            HomeOfflineEmptyState(
                message = uiState.error ?: "No catalog available offline.",
                onRetry = viewModel::refresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            uiState.error?.let { error ->
                NetworkErrorBanner(
                    message = error,
                    onDismiss = viewModel::clearError,
                )
            }
            SwipeRefresh(
                state = swipeRefreshState,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    BannerCarousel(
                        banners = uiState.banners,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item {
                    CategoryCircleRow(
                        onCategorySelected = { id, name ->
                            onNavigateToCategory(id, name)
                        },
                        onMoreClick = onNavigateToCategories,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }

                item {
                    PopularCategoriesSection(
                        onSeeAll = onNavigateToCategories,
                        onCategoryClick = onNavigateToCategory,
                        modifier = Modifier.padding(top = 28.dp),
                    )
                }

                item {
                    ProductCarouselSection(
                        title = "Best Selling",
                        products = uiState.bestSellers,
                        wishlistIds = wishlistIds,
                        onSeeAll = onNavigateToCategories,
                        onProductClick = onNavigateToProduct,
                        onWishlistToggle = viewModel::toggleWishlist,
                        modifier = Modifier.padding(top = 28.dp),
                    )
                }

                item {
                    ProductCarouselSection(
                        title = "New Arrivals 🆕",
                        products = uiState.newArrivals,
                        wishlistIds = wishlistIds,
                        onSeeAll = onNavigateToCategories,
                        onProductClick = onNavigateToProduct,
                        onWishlistToggle = viewModel::toggleWishlist,
                        modifier = Modifier.padding(top = 28.dp),
                    )
                }

                item {
                    WeddingCollectionSection(
                        products = uiState.weddingCollection,
                        wishlistIds = wishlistIds,
                        onSeeAll = {
                            onNavigateToCategory(
                                JewelryCategoryType.WEDDING_COLLECTION.id,
                                JewelryCategoryType.WEDDING_COLLECTION.displayName,
                            )
                        },
                        onProductClick = onNavigateToProduct,
                        onWishlistToggle = viewModel::toggleWishlist,
                        modifier = Modifier.padding(top = 28.dp),
                    )
                }

                item {
                    StoreTrustBadges(
                        certifications = uiState.storeInfo?.certifications.orEmpty(),
                        modifier = Modifier.padding(top = 28.dp, start = 16.dp, end = 16.dp),
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun HomeTopBar(
    wishlistCount: Int,
    onMenuClick: () -> Unit,
    onWishlistClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Menu",
                tint = Color.White,
            )
        }

        Text(
            text = "LuxeGems",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            color = RoseGold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )

        Row {
            IconButton(onClick = onWishlistClick) {
                BadgedBox(
                    badge = {
                        if (wishlistCount > 0) {
                            Badge(containerColor = RoseGold) {
                                Text(
                                    text = wishlistCount.coerceAtMost(99).toString(),
                                    fontSize = 10.sp,
                                    color = Color.White,
                                )
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = Color.White,
                    )
                }
            }
            IconButton(onClick = { /* bag / enquiries */ }) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = "Bag",
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun HomeSearchBar(
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ChampagneLight)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = WarmGray,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Search for jewelry, metals and more...",
                fontFamily = DMSans,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = WarmGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        IconButton(onClick = onFilterClick) {
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = "Filter",
                tint = Champagne,
            )
        }
    }
}

private data class CategoryChip(
    val id: String,
    val label: String,
    val icon: ImageVector,
)

private val homeCategoryChips = listOf(
    CategoryChip("women", "Women", Icons.Outlined.Woman),
    CategoryChip(JewelryCategoryType.MENS_JEWELRY.id, "Men", Icons.Outlined.Man),
    CategoryChip(JewelryCategoryType.RINGS.id, "Rings", Icons.Outlined.Diamond),
    CategoryChip(JewelryCategoryType.NECKLACES.id, "Necklaces", Icons.Outlined.Diamond),
    CategoryChip(JewelryCategoryType.EARRINGS.id, "Earrings", Icons.Outlined.Diamond),
    CategoryChip(JewelryCategoryType.BANGLES.id, "Bangles", Icons.Outlined.Diamond),
    CategoryChip(JewelryCategoryType.SETS.id, "Sets", Icons.Outlined.Diamond),
    CategoryChip("more", "More", Icons.Outlined.GridView),
)

@Composable
private fun CategoryCircleRow(
    onCategorySelected: (String, String) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedId by remember { mutableStateOf<String?>(null) }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(homeCategoryChips) { chip ->
            val selected = selectedId == chip.id
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(68.dp)
                    .clickable {
                        selectedId = chip.id
                        if (chip.id == "more") {
                            onMoreClick()
                        } else {
                            onCategorySelected(chip.id, chip.label)
                        }
                    },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(60.dp)
                        .border(
                            width = 1.5.dp,
                            color = if (selected) DeepNavy else DeepNavy.copy(alpha = 0.35f),
                            shape = CircleShape,
                        )
                        .background(
                            color = if (selected) DeepNavy else Color.Transparent,
                            shape = CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = chip.icon,
                        contentDescription = chip.label,
                        tint = if (selected) Champagne else DeepNavy,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = chip.label,
                    fontFamily = DMSans,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = CharcoalDark,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

private data class PopularCategoryCard(
    val categoryId: String,
    val title: String,
    val itemCount: String,
    val imageUrl: String,
)

private val popularCategoryCards = listOf(
    PopularCategoryCard(
        categoryId = JewelryCategoryType.RINGS.id,
        title = "RINGS",
        itemCount = "120+ Items",
        imageUrl = "https://images.unsplash.com/photo-1603561596112-0a1327577fb4?auto=format&fit=crop&w=600&q=80",
    ),
    PopularCategoryCard(
        categoryId = JewelryCategoryType.NECKLACES.id,
        title = "NECKLACES",
        itemCount = "150+ Items",
        imageUrl = "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&w=600&q=80",
    ),
    PopularCategoryCard(
        categoryId = JewelryCategoryType.SETS.id,
        title = "SETS",
        itemCount = "80+ Items",
        imageUrl = "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?auto=format&fit=crop&w=600&q=80",
    ),
)

@Composable
private fun PopularCategoriesSection(
    onSeeAll: () -> Unit,
    onCategoryClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Popular Categories",
            onSeeAll = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(popularCategoryCards) { card ->
                PopularCategoryCardItem(
                    card = card,
                    onClick = { onCategoryClick(card.categoryId, card.title) },
                )
            }
        }
    }
}

@Composable
private fun PopularCategoryCardItem(
    card: PopularCategoryCard,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(180.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = card.imageUrl,
            contentDescription = card.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        ) {
            Text(
                text = card.title,
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
            )
            Text(
                text = card.itemCount,
                fontFamily = DMSans,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                color = Champagne.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ProductCarouselSection(
    title: String,
    products: List<JewelryProduct>,
    wishlistIds: Set<String>,
    onSeeAll: () -> Unit,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (JewelryProduct) -> Unit,
    modifier: Modifier = Modifier,
    staggered: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = title,
            onSeeAll = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        if (products.isEmpty()) {
            Text(
                text = "No products yet",
                fontFamily = DMSans,
                fontSize = 13.sp,
                color = WarmGray,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(products, key = { _, product -> product.id }) { index, product ->
                    JewelryProductCard(
                        product = product,
                        isWishlisted = product.id in wishlistIds,
                        onWishlistClick = { onWishlistToggle(product) },
                        onClick = { onProductClick(product.id) },
                        modifier = if (staggered && index % 2 == 1) {
                            Modifier.offset(y = 16.dp)
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WeddingCollectionSection(
    products: List<JewelryProduct>,
    wishlistIds: Set<String>,
    onSeeAll: () -> Unit,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (JewelryProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Wedding Collection 💍",
            onSeeAll = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .border(1.5.dp, RoseGold, RoundedCornerShape(14.dp))
                .background(DeepNavy.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
                .padding(16.dp),
        ) {
            Column {
                Text(
                    text = "Explore the finest bridal jewelry",
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = DeepNavy,
                )
                Text(
                    text = "Timeless designs for your special day",
                    fontFamily = DMSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = WarmGray,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                if (products.isEmpty()) {
                    Text(
                        text = "Bridal collection coming soon",
                        fontFamily = DMSans,
                        fontSize = 13.sp,
                        color = WarmGray,
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(products, key = { it.id }) { product ->
                            JewelryProductCard(
                                product = product,
                                isWishlisted = product.id in wishlistIds,
                                onWishlistClick = { onWishlistToggle(product) },
                                onClick = { onProductClick(product.id) },
                                showWeddingBorder = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = CharcoalDark,
        )
        Text(
            text = "See All",
            fontFamily = DMSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = RoseGold,
            modifier = Modifier.clickable(onClick = onSeeAll),
        )
    }
}

@Composable
private fun StoreTrustBadges(
    certifications: List<String>,
    modifier: Modifier = Modifier,
) {
    val badges = if (certifications.isNotEmpty()) {
        certifications.take(4)
    } else {
        listOf("BIS Hallmark", "GIA Certified", "Free Shipping", "Easy Returns")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ChampagneLight)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        badges.forEachIndexed { index, badge ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(WarmGray.copy(alpha = 0.25f)),
                )
            }
            Text(
                text = badge,
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = DeepNavy.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeOfflineEmptyState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Diamond,
            contentDescription = null,
            tint = RoseGold,
            modifier = Modifier.size(72.dp),
        )
        Text(
            text = "You're offline",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DeepNavy,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = message,
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
        LuxePrimaryButton(
            text = "Retry",
            onClick = onRetry,
            modifier = Modifier.width(200.dp),
        )
    }
}
