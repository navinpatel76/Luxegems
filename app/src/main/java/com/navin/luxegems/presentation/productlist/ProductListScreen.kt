package com.navin.luxegems.presentation.productlist

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.components.JewelryProductCard
import com.navin.luxegems.ui.components.JewelryProductListRow
import com.navin.luxegems.ui.components.LuxeFilterChip
import com.navin.luxegems.ui.components.NetworkErrorBanner
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    onProductClick: (String) -> Unit,
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = uiState.isRefreshing)

    LaunchedEffect(Unit) {
        viewModel.onScreenVisible()
    }

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }
                },
                title = {
                    Text(
                        text = uiState.categoryName,
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = Champagne,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                },
                actions = {
                    IconButton(onClick = onSearch) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TopBarBg),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            uiState.refreshError?.let { error ->
                NetworkErrorBanner(
                    message = error,
                    onDismiss = viewModel::clearRefreshError,
                )
            }
            FilterSortRow(
                filterState = uiState.filterState,
                viewType = uiState.viewType,
                activeFilterCount = uiState.activeFilterCount,
                onSortSelected = viewModel::setSortOption,
                onMetalFilterSelected = viewModel::setQuickMetalFilter,
                onToggleView = viewModel::toggleViewType,
                onOpenFilters = {
                    viewModel.stageFilterNavigation()
                    onOpenFilters()
                },
            )

            HorizontalDivider(color = WarmGray.copy(alpha = 0.15f))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = RoseGold)
                    }
                }
                uiState.displayProducts.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No jewelry found 💎",
                                fontFamily = CormorantGaramond,
                                fontWeight = FontWeight.Medium,
                                fontSize = 20.sp,
                                color = DeepNavy.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Pull down to refresh from Firestore",
                                fontFamily = DMSans,
                                fontSize = 13.sp,
                                color = WarmGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .padding(horizontal = 24.dp),
                            )
                        }
                    }
                }
                else -> {
                    SwipeRefresh(
                        state = swipeRefreshState,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        when (uiState.viewType) {
                            ViewType.GRID -> ProductGrid(
                                products = uiState.displayProducts,
                                wishlistIds = wishlistIds,
                                onProductClick = onProductClick,
                                onWishlistToggle = viewModel::toggleWishlist,
                            )
                            ViewType.LIST -> ProductListColumn(
                                products = uiState.displayProducts,
                                wishlistIds = wishlistIds,
                                onProductClick = onProductClick,
                                onWishlistToggle = viewModel::toggleWishlist,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSortRow(
    filterState: com.navin.luxegems.domain.model.FilterState,
    viewType: ViewType,
    activeFilterCount: Int,
    onSortSelected: (SortOption) -> Unit,
    onMetalFilterSelected: (Set<MetalType>) -> Unit,
    onToggleView: () -> Unit,
    onOpenFilters: () -> Unit,
) {
    var priceMenuExpanded by remember { mutableStateOf(false) }
    var metalMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvoryWhite)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LuxeFilterChip(
                label = "Popular",
                selected = filterState.sortOption == SortOption.POPULAR,
                onClick = { onSortSelected(SortOption.POPULAR) },
            )
            LuxeFilterChip(
                label = "New Arrivals",
                selected = filterState.sortOption == SortOption.NEWEST,
                onClick = { onSortSelected(SortOption.NEWEST) },
            )

            Box {
                LuxeFilterChip(
                    label = when (filterState.sortOption) {
                        SortOption.PRICE_LOW_HIGH -> "Price ↑"
                        SortOption.PRICE_HIGH_LOW -> "Price ↓"
                        else -> "Price ▾"
                    },
                    selected = filterState.sortOption == SortOption.PRICE_LOW_HIGH ||
                        filterState.sortOption == SortOption.PRICE_HIGH_LOW,
                    onClick = { priceMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = priceMenuExpanded,
                    onDismissRequest = { priceMenuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Low to High") },
                        onClick = {
                            onSortSelected(SortOption.PRICE_LOW_HIGH)
                            priceMenuExpanded = false
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("High to Low") },
                        onClick = {
                            onSortSelected(SortOption.PRICE_HIGH_LOW)
                            priceMenuExpanded = false
                        },
                    )
                }
            }

            Box {
                val metalLabel = if (filterState.selectedMetalTypes.isEmpty()) {
                    "Metal ▾"
                } else {
                    "Metal (${filterState.selectedMetalTypes.size})"
                }
                LuxeFilterChip(
                    label = metalLabel,
                    selected = filterState.selectedMetalTypes.isNotEmpty(),
                    onClick = { metalMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = metalMenuExpanded,
                    onDismissRequest = { metalMenuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("All Metals") },
                        onClick = {
                            onMetalFilterSelected(emptySet())
                            metalMenuExpanded = false
                        },
                    )
                    MetalType.entries.take(6).forEach { metal ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = metal.displayName,
                                    fontWeight = if (metal in filterState.selectedMetalTypes) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                )
                            },
                            onClick = {
                                val updated = if (metal in filterState.selectedMetalTypes) {
                                    filterState.selectedMetalTypes - metal
                                } else {
                                    filterState.selectedMetalTypes + metal
                                }
                                onMetalFilterSelected(updated)
                            },
                        )
                    }
                }
            }

            if (activeFilterCount > 0) {
                LuxeFilterChip(
                    label = "Filters ($activeFilterCount)",
                    selected = true,
                    onClick = onOpenFilters,
                    selectedContainerColor = RoseGold,
                    selectedContentColor = CharcoalDark,
                )
            }
        }

        IconButton(onClick = onToggleView) {
            Icon(
                imageVector = if (viewType == ViewType.GRID) {
                    Icons.Outlined.ViewList
                } else {
                    Icons.Filled.GridView
                },
                contentDescription = "Toggle view",
                tint = DeepNavy,
            )
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<JewelryProduct>,
    wishlistIds: Set<String>,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (JewelryProduct) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(products, key = { it.id }) { product ->
            JewelryProductCard(
                product = product,
                isWishlisted = product.id in wishlistIds,
                onWishlistClick = { onWishlistToggle(product) },
                onClick = { onProductClick(product.id) },
                fillCell = true,
            )
        }
    }
}

@Composable
private fun ProductListColumn(
    products: List<JewelryProduct>,
    wishlistIds: Set<String>,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (JewelryProduct) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(products, key = { _, product -> product.id }) { _, product ->
            JewelryProductListRow(
                product = product,
                isWishlisted = product.id in wishlistIds,
                onWishlistClick = { onWishlistToggle(product) },
                onClick = { onProductClick(product.id) },
            )
        }
    }
}
