package com.navin.luxegems.presentation.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.ui.components.JewelryProductListRow
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentlyViewedScreen(
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    viewModel: RecentlyViewedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Recently Viewed",
                        fontFamily = CormorantGaramond,
                        fontWeight = FontWeight.SemiBold,
                        color = RoseGold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Champagne)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TopBarBg),
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = RoseGold)
                }
            }

            uiState.products.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "No recently viewed items",
                        fontFamily = CormorantGaramond,
                        fontSize = 20.sp,
                        color = WarmGray,
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.products, key = { it.id }) { product ->
                        JewelryProductListRow(
                            product = product,
                            isWishlisted = product.id in wishlistIds,
                            onWishlistClick = { viewModel.toggleWishlist(product) },
                            onClick = { onProductClick(product.id) },
                        )
                    }
                }
            }
        }
    }
}
