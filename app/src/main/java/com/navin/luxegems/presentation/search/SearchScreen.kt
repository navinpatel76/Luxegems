package com.navin.luxegems.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.components.JewelryProductCard
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onCategoryClick: (String, String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistProductIds.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            SearchTopBar(
                query = uiState.query,
                focusRequester = focusRequester,
                onQueryChange = viewModel::updateQuery,
                onSearch = viewModel::submitSearch,
                onBack = onBack,
                onClear = { viewModel.updateQuery("") },
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = RoseGold)
                }
            }

            uiState.hasQuery -> {
                SearchResultsContent(
                    modifier = Modifier.padding(padding),
                    uiState = uiState,
                    wishlistIds = wishlistIds,
                    onProductClick = onProductClick,
                    onSuggestionClick = viewModel::submitSearch,
                    onWishlistClick = viewModel::toggleWishlist,
                )
            }

            else -> {
                SearchEmptyContent(
                    modifier = Modifier.padding(padding),
                    uiState = uiState,
                    onRecentClick = viewModel::submitSearch,
                    onRecentDismiss = viewModel::removeRecentSearch,
                    onTrendingClick = viewModel::submitSearch,
                    onCategoryClick = onCategoryClick,
                )
            }
        }
    }
}

@Composable
private fun SearchTopBar(
    query: String,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Champagne)
        }
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            placeholder = {
                Text(
                    "Search for rings, necklaces, gold…",
                    fontFamily = DMSans,
                    color = WarmGray,
                    fontSize = 14.sp,
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = RoseGold)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = WarmGray)
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg,
                focusedIndicatorColor = DeepNavy,
                unfocusedIndicatorColor = DeepNavy.copy(alpha = 0.4f),
                cursorColor = RoseGold,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchEmptyContent(
    modifier: Modifier = Modifier,
    uiState: SearchUiState,
    onRecentClick: (String) -> Unit,
    onRecentDismiss: (String) -> Unit,
    onTrendingClick: (String) -> Unit,
    onCategoryClick: (String, String) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        if (uiState.recentSearches.isNotEmpty()) {
            SectionTitle("Recent Searches")
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.recentSearches.forEach { term ->
                    InputChip(
                        selected = false,
                        onClick = { onRecentClick(term) },
                        label = { Text(term, fontFamily = DMSans) },
                        trailingIcon = {
                            IconButton(
                                onClick = { onRecentDismiss(term) },
                                modifier = Modifier.size(18.dp),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp))
                            }
                        },
                        colors = InputChipDefaults.inputChipColors(
                            containerColor = CardBg,
                            labelColor = CharcoalDark,
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        SectionTitle("Trending Searches")
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TRENDING_SEARCHES.forEach { term ->
                InputChip(
                    selected = false,
                    onClick = { onTrendingClick(term) },
                    label = { Text(term, fontFamily = DMSans) },
                    colors = InputChipDefaults.inputChipColors(
                        containerColor = RoseGold.copy(alpha = 0.12f),
                        labelColor = DeepNavy,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle("Browse by Category")
        Spacer(modifier = Modifier.height(12.dp))
        uiState.browseCategories.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { category ->
                    CategoryMiniTile(
                        modifier = Modifier.weight(1f),
                        item = category,
                        onClick = { onCategoryClick(category.id, category.name) },
                    )
                }
                repeat(3 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CategoryMiniTile(
    item: SearchCategoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(CardBg, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = item.emoji, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.name,
            fontFamily = DMSans,
            fontSize = 12.sp,
            color = CharcoalDark,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchResultsContent(
    modifier: Modifier = Modifier,
    uiState: SearchUiState,
    wishlistIds: Set<String>,
    onProductClick: (String) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onWishlistClick: (JewelryProduct) -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "${uiState.resultCount} results for '${uiState.query}'",
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        if (uiState.results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "No jewelry found for '${uiState.query}' 💎",
                    fontFamily = CormorantGaramond,
                    fontSize = 22.sp,
                    color = DeepNavy,
                    textAlign = TextAlign.Center,
                )
                if (uiState.similarSuggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Try searching for:", fontFamily = DMSans, color = WarmGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.similarSuggestions.forEach { term ->
                            InputChip(
                                selected = false,
                                onClick = { onSuggestionClick(term) },
                                label = { Text(term, fontFamily = DMSans) },
                                colors = InputChipDefaults.inputChipColors(
                                    containerColor = RoseGold.copy(alpha = 0.12f),
                                    labelColor = DeepNavy,
                                ),
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.results, key = { it.id }) { product ->
                    Column {
                        JewelryProductCard(
                            product = product,
                            isWishlisted = product.id in wishlistIds,
                            onWishlistClick = { onWishlistClick(product) },
                            onClick = { onProductClick(product.id) },
                            fillCell = true,
                        )
                        Text(
                            text = buildHighlightedText(product.name, uiState.query),
                            fontFamily = DMSans,
                            fontSize = 12.sp,
                            color = CharcoalDark,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                            maxLines = 2,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontFamily = CormorantGaramond,
        fontSize = 20.sp,
        color = DeepNavy,
    )
}
