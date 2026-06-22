package com.navin.luxegems.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object LuxeShapes {
    val Small = RoundedCornerShape(8.dp)
    val Medium = RoundedCornerShape(16.dp)
    val Large = RoundedCornerShape(24.dp)
    val ProductCard = RoundedCornerShape(12.dp)
    val Button = RoundedCornerShape(50.dp)
}

val LuxeMaterialShapes = Shapes(
    extraSmall = LuxeShapes.Small,
    small = LuxeShapes.Small,
    medium = LuxeShapes.Medium,
    large = LuxeShapes.Large,
    extraLarge = LuxeShapes.Large,
)
