package com.navin.luxegems.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.theme.CardBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.HeartColor
import com.navin.luxegems.ui.theme.LuxeShapes
import com.navin.luxegems.ui.theme.PriceColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.StarGold
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter

private val ProductCardWidth = 168.dp
private val ProductCardImageSize = 168.dp
private val ProductCardDetailsHeight = 112.dp
private val ProductCardNameHeight = 36.dp
private val ProductCardRatingRowHeight = 18.dp

@Composable
fun JewelryProductCard(
    product: JewelryProduct,
    isWishlisted: Boolean,
    onWishlistClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showWeddingBorder: Boolean = false,
    fillCell: Boolean = false,
) {
    val cardModifier = modifier
        .then(
            if (fillCell) {
                Modifier.fillMaxWidth()
            } else {
                Modifier
                    .width(ProductCardWidth)
                    .height(ProductCardImageSize + ProductCardDetailsHeight)
            },
        )
        .then(
            if (showWeddingBorder) {
                Modifier.border(1.5.dp, RoseGold, LuxeShapes.ProductCard)
            } else {
                Modifier
            },
        )
        .clickable(onClick = onClick)

    Card(
        modifier = cardModifier,
        shape = LuxeShapes.ProductCard,
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (fillCell) {
                            Modifier.aspectRatio(1f)
                        } else {
                            Modifier.height(ProductCardImageSize)
                        },
                    )
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            ) {
                LuxeProductImage(
                    model = product.thumbnailUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                if (product.isNewArrival) {
                    Text(
                        text = "New",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = Champagne,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(DeepNavy, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onWishlistClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp),
                ) {
                    Icon(
                        imageVector = if (isWishlisted) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (isWishlisted) {
                            "Remove from wishlist"
                        } else {
                            "Add to wishlist"
                        },
                        tint = if (isWishlisted) HeartColor else Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ProductCardDetailsHeight)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Text(
                    text = product.brand,
                    fontFamily = DMSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = WarmGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.name,
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = CharcoalDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .height(ProductCardNameHeight),
                )

                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = PriceFormatter.format(product.price),
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PriceColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    product.originalPrice?.takeIf { it > product.price }?.let { original ->
                        Text(
                            text = PriceFormatter.format(original),
                            fontFamily = DMSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            color = WarmGray,
                            textDecoration = TextDecoration.LineThrough,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .height(ProductCardRatingRowHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (product.rating > 0f) {
                        Text(
                            text = "★",
                            fontSize = 11.sp,
                            color = StarGold,
                        )
                        Text(
                            text = "%.1f".format(product.rating),
                            fontFamily = DMSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = CharcoalDark,
                            modifier = Modifier.padding(start = 2.dp),
                        )
                        if (product.reviewCount > 0) {
                            Text(
                                text = " (${product.reviewCount})",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.sp,
                                color = WarmGray,
                            )
                        }
                    }
                }
            }
        }
    }
}
