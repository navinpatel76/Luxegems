package com.navin.luxegems.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CharcoalDark
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.WarmGray

@Composable
fun LuxeFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = DeepNavy,
    selectedContentColor: Color = Champagne,
) {
    Text(
        text = label,
        fontFamily = DMSans,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = if (selected) selectedContentColor else CharcoalDark,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
        modifier = modifier
            .background(if (selected) selectedContainerColor else Color.White, RoundedCornerShape(50.dp))
            .border(
                width = 1.dp,
                color = if (selected) selectedContainerColor else WarmGray.copy(alpha = 0.35f),
                shape = RoundedCornerShape(50.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
