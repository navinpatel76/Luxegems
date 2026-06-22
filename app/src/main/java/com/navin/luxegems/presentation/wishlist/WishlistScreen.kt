package com.navin.luxegems.presentation.wishlist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.IvoryWhite
import com.navin.luxegems.ui.theme.LightGray
import com.navin.luxegems.ui.theme.PriceColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.SageGreen
import com.navin.luxegems.ui.theme.TopBarBg
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    onBack: () -> Unit,
    onEnquireWishlist: (productId: String) -> Unit,
    viewModel: WishlistViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = IvoryWhite,
        topBar = {
            WishlistTopBar(
                itemCount = uiState.itemCount,
                isEditMode = uiState.isEditMode,
                onBack = onBack,
                onEditToggle = viewModel::toggleEditMode,
            )
        },
        bottomBar = {
            if (uiState.items.isNotEmpty()) {
                WishlistBottomBar(
                    enabled = uiState.items.isNotEmpty(),
                    onEnquire = {
                        viewModel.prepareEnquiryNavigation()?.let(onEnquireWishlist)
                    },
                )
            }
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

            uiState.items.isEmpty() -> {
                WishlistEmptyState(modifier = Modifier.padding(padding))
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(
                        items = uiState.items,
                        key = { it.productId },
                    ) { item ->
                        val quantity = uiState.quantities[item.productId] ?: 1
                        SwipeableWishlistItem(
                            item = item,
                            quantity = quantity,
                            isEditMode = uiState.isEditMode,
                            onDelete = { viewModel.removeItem(item.productId) },
                            onIncrement = { viewModel.incrementQuantity(item.productId) },
                            onDecrement = { viewModel.decrementQuantity(item.productId) },
                        )
                    }

                    item {
                        PromoCodeSection(
                            promoCode = uiState.promoCode,
                            promoApplied = uiState.promoApplied,
                            onPromoChange = viewModel::updatePromoCode,
                            onApply = viewModel::applyPromoCode,
                        )
                    }

                    item {
                        SummarySection(
                            subtotal = uiState.subtotal,
                            estimatedTax = uiState.estimatedTax,
                            total = uiState.total,
                            promoApplied = uiState.promoApplied,
                            promoDiscountPercent = uiState.promoDiscountPercent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WishlistTopBar(
    itemCount: Int,
    isEditMode: Boolean,
    onBack: () -> Unit,
    onEditToggle: () -> Unit,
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
            text = "My Wishlist ($itemCount)",
            modifier = Modifier.weight(1f),
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = Champagne,
        )
        TextButton(onClick = onEditToggle) {
            Text(
                text = if (isEditMode) "Done" else "Edit",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                color = RoseGold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableWishlistItem(
    item: WishlistItem,
    quantity: Int,
    isEditMode: Boolean,
    onDelete: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoseGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = RoseGold,
                    modifier = Modifier.padding(end = 24.dp),
                )
            }
        },
        content = {
            WishlistItemCard(
                item = item,
                quantity = quantity,
                showDelete = isEditMode,
                onDelete = onDelete,
                onIncrement = onIncrement,
                onDecrement = onDecrement,
            )
        },
    )
}

@Composable
private fun WishlistItemCard(
    item: WishlistItem,
    quantity: Int,
    showDelete: Boolean,
    onDelete: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box {
            if (showDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = WarmGray,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.productName,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Champagne.copy(alpha = 0.4f)),
                    contentScale = ContentScale.Crop,
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productName,
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CharcoalDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildMetalStoneLabel(item),
                        fontFamily = DMSans,
                        fontSize = 12.sp,
                        color = WarmGray,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = PriceFormatter.format(item.price),
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = PriceColor,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuantitySelector(
                        quantity = quantity,
                        onIncrement = onIncrement,
                        onDecrement = onDecrement,
                    )
                }
            }
        }
    }
}

private fun buildMetalStoneLabel(item: WishlistItem): String {
    val metal = "Metal: ${item.metalType}"
    return if (item.stoneType.isNotBlank()) {
        "$metal • Stone: ${item.stoneType}"
    } else {
        metal
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onDecrement,
            modifier = Modifier
                .size(32.dp)
                .border(1.dp, LightGray, RoundedCornerShape(8.dp)),
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease",
                tint = DeepNavy,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = quantity.toString(),
            fontFamily = DMSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = CharcoalDark,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.Center,
        )
        IconButton(
            onClick = onIncrement,
            modifier = Modifier
                .size(32.dp)
                .border(1.dp, LightGray, RoundedCornerShape(8.dp)),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                tint = DeepNavy,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun PromoCodeSection(
    promoCode: String,
    promoApplied: Boolean,
    onPromoChange: (String) -> Unit,
    onApply: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.ConfirmationNumber,
                    contentDescription = null,
                    tint = RoseGold,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Have a promo code?",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = CharcoalDark,
                    )
                    Text(
                        text = "Enter code for special pricing",
                        fontFamily = DMSans,
                        fontSize = 12.sp,
                        color = WarmGray,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = onPromoChange,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text("Enter code", fontFamily = DMSans, color = WarmGray)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onApply() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        cursorColor = RoseGold,
                    ),
                    shape = RoundedCornerShape(10.dp),
                )
                TextButton(onClick = onApply) {
                    Text(
                        text = if (promoApplied) "Applied ✓" else "Apply",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        color = if (promoApplied) SageGreen else RoseGold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "For offline purchase only",
                fontFamily = DMSans,
                fontSize = 11.sp,
                color = WarmGray,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            )
        }
    }
}

@Composable
private fun SummarySection(
    subtotal: Double,
    estimatedTax: Double,
    total: Double,
    promoApplied: Boolean,
    promoDiscountPercent: Int,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SummaryRow(label = "Subtotal", value = PriceFormatter.format(subtotal))
            if (promoApplied) {
                SummaryRow(
                    label = "Promo ($promoDiscountPercent% off)",
                    value = "− ${PriceFormatter.format(subtotal * promoDiscountPercent / 100)}",
                    valueColor = SageGreen,
                )
            }
            SummaryRow(
                label = "Free Shipping on all orders",
                value = "FREE",
                valueColor = SageGreen,
            )
            SummaryRow(label = "Estimated Tax", value = PriceFormatter.format(estimatedTax))
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = LightGray,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total",
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = CharcoalDark,
                )
                Text(
                    text = PriceFormatter.format(total),
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = PriceColor,
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = CharcoalDark,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
        )
        Text(
            text = value,
            fontFamily = DMSans,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = valueColor,
        )
    }
}

@Composable
private fun WishlistBottomBar(
    enabled: Boolean,
    onEnquire: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvoryWhite)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = onEnquire,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepNavy,
                contentColor = Champagne,
                disabledContainerColor = DeepNavy.copy(alpha = 0.4f),
            ),
        ) {
            Text(
                text = "Enquire About Wishlist →",
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "🔒 Secure Enquiry • 100% Authentic Products",
            fontFamily = DMSans,
            fontSize = 12.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WishlistEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(60.dp))
                .background(Champagne.copy(alpha = 0.35f))
                .border(2.dp, RoseGold.copy(alpha = 0.5f), RoundedCornerShape(60.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = RoseGold,
                modifier = Modifier.size(48.dp),
            )
        }
        Icon(
            imageVector = Icons.Outlined.Diamond,
            contentDescription = null,
            tint = RoseGold.copy(alpha = 0.6f),
            modifier = Modifier
                .padding(top = 12.dp)
                .size(24.dp),
        )
        Text(
            text = "Your Wishlist Awaits",
            fontFamily = CormorantGaramond,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DeepNavy,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp),
        )
        Text(
            text = "Save the pieces you love and enquire when you're ready to make them yours.",
            fontFamily = DMSans,
            fontSize = 14.sp,
            color = WarmGray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
