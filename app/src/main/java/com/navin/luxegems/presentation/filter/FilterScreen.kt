package com.navin.luxegems.presentation.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.SortOption
import com.navin.luxegems.domain.enums.StoneType
import com.navin.luxegems.domain.model.FilterState
import com.navin.luxegems.ui.components.LuxeFilterChip
import com.navin.luxegems.ui.components.LuxeFilledButton
import com.navin.luxegems.ui.components.LuxePrimaryButton
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.LuxeShapes
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterScreen(
    onBack: () -> Unit,
    onApplied: () -> Unit,
    viewModel: FilterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            FilterTopBar(
                onBack = onBack,
                onReset = viewModel::resetFilters,
            )
        },
        bottomBar = {
            LuxeFilledButton(
                text = "Apply Filters (${uiState.matchingItemCount} Items)",
                onClick = { viewModel.applyFilters(onApplied) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                FilterSectionTitle("Sort By")
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterViewModel.sortOptions.forEach { option ->
                        LuxeFilterChip(
                            label = when (option) {
                                SortOption.NEWEST -> "New Arrivals"
                                SortOption.PRICE_LOW_HIGH -> "Price: Low to High"
                                SortOption.PRICE_HIGH_LOW -> "Price: High to Low"
                                else -> option.displayName
                            },
                            selected = uiState.filterState.sortOption == option,
                            onClick = {
                                viewModel.updateFilter { it.copy(sortOption = option) }
                            },
                        )
                    }
                }
            }

            item {
                FilterSectionTitle("Category")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(FilterViewModel.filterCategories) { category ->
                        CategoryIconChip(
                            emoji = category.emoji,
                            label = category.label,
                            selected = category.id in uiState.filterState.selectedCategories,
                            onClick = {
                                viewModel.updateFilter { filter ->
                                    val updated = if (category.id in filter.selectedCategories) {
                                        filter.selectedCategories - category.id
                                    } else {
                                        filter.selectedCategories + category.id
                                    }
                                    filter.copy(selectedCategories = updated)
                                }
                            },
                        )
                    }
                }
            }

            item {
                FilterSectionTitle("Price Range")
                PriceRangeSection(
                    priceRange = uiState.filterState.priceRange,
                    onRangeChanged = { range ->
                        viewModel.updateFilter { it.copy(priceRange = range) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item {
                FilterSectionTitle("Metal Type")
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterViewModel.metalOptions.forEach { metal ->
                        LuxeFilterChip(
                            label = metal.displayName,
                            selected = metal in uiState.filterState.selectedMetalTypes,
                            onClick = { toggleMetal(viewModel, uiState.filterState, metal) },
                        )
                    }
                }
            }

            item {
                FilterSectionTitle("Stone Type")
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterViewModel.stoneOptions.forEach { stone ->
                        LuxeFilterChip(
                            label = stone.displayName,
                            selected = stone in uiState.filterState.selectedStoneTypes,
                            onClick = { toggleStone(viewModel, uiState.filterState, stone) },
                        )
                    }
                }
            }

            item {
                FilterSectionTitle("Brand")
                if (uiState.availableBrands.isEmpty()) {
                    Text(
                        text = "Brands will appear when products are loaded",
                        fontFamily = DMSans,
                        fontSize = 13.sp,
                        color = WarmGray,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(uiState.availableBrands) { brand ->
                            LuxeFilterChip(
                                label = brand,
                                selected = brand in uiState.filterState.selectedBrands,
                                onClick = {
                                    viewModel.updateFilter { filter ->
                                        val updated = if (brand in filter.selectedBrands) {
                                            filter.selectedBrands - brand
                                        } else {
                                            filter.selectedBrands + brand
                                        }
                                        filter.copy(selectedBrands = updated)
                                    }
                                },
                            )
                        }
                    }
                }
            }

            item {
                FilterSectionTitle("Rating")
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterViewModel.ratingOptions.forEach { (rating, label) ->
                        LuxeFilterChip(
                            label = label,
                            selected = uiState.filterState.minRating == rating,
                            onClick = {
                                viewModel.updateFilter { filter ->
                                    val newRating = if (filter.minRating == rating) 0f else rating
                                    filter.copy(minRating = newRating)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTopBar(
    onBack: () -> Unit,
    onReset: () -> Unit,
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
                tint = Champagne,
            )
        }
        Text(
            text = "Filters",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = Champagne,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "Reset",
            fontFamily = DMSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = RoseGold,
            modifier = Modifier
                .clickable(onClick = onReset)
                .padding(end = 16.dp),
        )
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        fontFamily = CormorantGaramond,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = CharcoalDark,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 12.dp),
    )
}

@Composable
private fun CategoryIconChip(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) DeepNavy else Color.White)
                .border(
                    width = 1.dp,
                    color = if (selected) DeepNavy else WarmGray.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp),
                ),
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }
        Text(
            text = label,
            fontFamily = DMSans,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = if (selected) DeepNavy else WarmGray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PriceRangeSection(
    priceRange: ClosedFloatingPointRange<Float>,
    onRangeChanged: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatPriceLabel(priceRange.start),
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = DeepNavy,
            )
            Text(
                text = formatPriceLabel(priceRange.endInclusive),
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = DeepNavy,
            )
        }
        RangeSlider(
            value = priceRange.start..priceRange.endInclusive,
            onValueChange = { range ->
                onRangeChanged(range.start..range.endInclusive)
            },
            valueRange = 500f..500_000f,
            colors = SliderDefaults.colors(
                thumbColor = RoseGold,
                activeTrackColor = RoseGold,
                inactiveTrackColor = WarmGray.copy(alpha = 0.25f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "₹500",
                fontFamily = DMSans,
                fontSize = 11.sp,
                color = WarmGray,
            )
            Text(
                text = "₹5,00,000",
                fontFamily = DMSans,
                fontSize = 11.sp,
                color = WarmGray,
            )
        }
    }
}

private fun formatPriceLabel(value: Float): String {
    val rounded = ((value / 500f).roundToInt() * 500).coerceIn(0, 500_000)
    return PriceFormatter.format(rounded.toDouble())
}

private fun toggleMetal(
    viewModel: FilterViewModel,
    filter: FilterState,
    metal: MetalType,
) {
    viewModel.updateFilter {
        val updated = if (metal in it.selectedMetalTypes) {
            it.selectedMetalTypes - metal
        } else {
            it.selectedMetalTypes + metal
        }
        it.copy(selectedMetalTypes = updated)
    }
}

private fun toggleStone(
    viewModel: FilterViewModel,
    filter: FilterState,
    stone: StoneType,
) {
    viewModel.updateFilter {
        val updated = if (stone in it.selectedStoneTypes) {
            it.selectedStoneTypes - stone
        } else {
            it.selectedStoneTypes + stone
        }
        it.copy(selectedStoneTypes = updated)
    }
}
