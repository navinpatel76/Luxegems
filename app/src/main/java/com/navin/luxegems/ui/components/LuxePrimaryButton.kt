package com.navin.luxegems.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun LuxePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    LuxeFilledButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
    )
}

@Composable
fun LuxeGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = com.navin.luxegems.ui.theme.CharcoalDark,
) {
    LuxeGoldFilledButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        contentColor = contentColor,
    )
}
