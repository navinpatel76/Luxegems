package com.navin.luxegems.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.navin.luxegems.R
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.RoseGoldLight
import com.navin.luxegems.ui.theme.StarGold
import kotlin.math.sin
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.lerp

@Composable
fun SparkleLottie(
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.sparkle),
    )

    Box(modifier = modifier) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.size(72.dp),
            )
        }
        SparkleParticles(modifier = Modifier.size(120.dp, 48.dp))
    }
}

@Composable
private fun SparkleParticles(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "sparkle")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sparkle_phase",
    )

    Canvas(modifier = modifier) {
        val centerY = size.height / 2f
        val sparklePositions = listOf(0.15f, 0.35f, 0.5f, 0.65f, 0.85f)
        sparklePositions.forEachIndexed { index, xFraction ->
            val x = size.width * xFraction
            val pulse = sin(Math.toRadians((phase + index * 72f).toDouble())).toFloat()
            val alpha = 0.35f + (pulse + 1f) * 0.325f
            val radius = 2.5f + (pulse + 1f) * 1.5f
            val color = lerp(RoseGoldLight, StarGold, (pulse + 1f) / 2f)

            rotate(degrees = phase + index * 45f, pivot = Offset(x, centerY)) {
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, centerY - pulse * 4f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.6f),
                    radius = radius * 0.45f,
                    center = Offset(x + radius, centerY - radius - pulse * 2f),
                )
            }
        }
    }
}
