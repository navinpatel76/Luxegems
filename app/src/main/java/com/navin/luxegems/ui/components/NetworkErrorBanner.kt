package com.navin.luxegems.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.RoseGold

@Composable
fun NetworkErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Dismiss",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DeepNavy.copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            fontFamily = DMSans,
            fontSize = 13.sp,
            color = Champagne,
        )
        TextButton(onClick = onDismiss) {
            Text(
                text = actionLabel,
                fontFamily = DMSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = RoseGold,
            )
        }
    }
}
