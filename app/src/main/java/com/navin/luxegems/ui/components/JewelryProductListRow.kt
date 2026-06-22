package com.navin.luxegems.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.navin.luxegems.ui.components.LuxeProductImage
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.HeartColor
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.WarmGray
import com.navin.luxegems.ui.util.PriceFormatter

@Composable
fun JewelryProductListRow(
    product: JewelryProduct,
    isWishlisted: Boolean,
    onWishlistClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(88.dp)) {
            LuxeProductImage(
                model = product.thumbnailUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = product.brand,
                fontFamily = DMSans,
                fontSize = 11.sp,
                color = WarmGray,
            )
            Text(
                text = product.name,
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = CharcoalDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = PriceFormatter.format(product.price),
                fontFamily = DMSans,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = RoseGold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        IconButton(onClick = onWishlistClick) {
            Icon(
                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = if (isWishlisted) HeartColor else WarmGray,
            )
        }
    }
}
