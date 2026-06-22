package com.navin.luxegems.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

private val LuxeLightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = Color.White,
    primaryContainer = NavyLight,
    onPrimaryContainer = Color.White,
    secondary = RoseGold,
    onSecondary = Color.White,
    secondaryContainer = RoseGoldLight,
    onSecondaryContainer = CharcoalDark,
    tertiary = Champagne,
    onTertiary = CharcoalDark,
    background = IvoryWhite,
    onBackground = CharcoalDark,
    surface = CardBg,
    onSurface = CharcoalDark,
    surfaceVariant = ChampagneLight,
    onSurfaceVariant = WarmGray,
    outline = LightGray,
    outlineVariant = Champagne,
    error = SaleRed,
    onError = Color.White,
    inversePrimary = RoseGoldLight,
)

@Composable
fun LuxegemsTheme(
    content: @Composable () -> Unit,
) {
    val systemUiController = rememberSystemUiController()

    SideEffect {
        systemUiController.setStatusBarColor(
            color = TopBarBg,
            darkIcons = false,
        )
        systemUiController.setNavigationBarColor(
            color = BottomNavBg,
            darkIcons = true,
        )
    }

    MaterialTheme(
        colorScheme = LuxeLightColorScheme,
        typography = LuxeTypography,
        shapes = LuxeMaterialShapes,
        content = content,
    )
}
