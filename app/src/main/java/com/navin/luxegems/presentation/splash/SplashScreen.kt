package com.navin.luxegems.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.navin.luxegems.ui.components.SparkleLottie
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.CormorantGaramond
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.RoseGold
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel) {
        viewModel.destination.collectLatest { destination ->
            when (destination) {
                SplashDestination.Onboarding -> onNavigateToOnboarding()
                SplashDestination.Home -> onNavigateToHome()
            }
        }
    }

    var animationsStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animationsStarted = true
    }

    val monogramScale by animateFloatAsState(
        targetValue = if (animationsStarted) 1f else 0.5f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "monogram_scale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (animationsStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 700, delayMillis = 200),
        label = "content_alpha",
    )
    val dividerWidth by animateDpAsState(
        targetValue = if (animationsStarted) 120.dp else 0.dp,
        animationSpec = tween(durationMillis = 800, delayMillis = 500, easing = FastOutSlowInEasing),
        label = "divider_width",
    )
    val taglineAlpha by animateFloatAsState(
        targetValue = if (animationsStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 900),
        label = "tagline_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .scale(monogramScale),
            ) {
                Text(
                    text = "LG",
                    fontFamily = CormorantGaramond,
                    fontWeight = FontWeight.Bold,
                    fontSize = 52.sp,
                    color = RoseGold,
                    letterSpacing = 2.sp,
                )
            }

            Text(
                text = "LuxeGems",
                fontFamily = CormorantGaramond,
                fontWeight = FontWeight.SemiBold,
                fontSize = 36.sp,
                color = RoseGold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.alpha(contentAlpha),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .height(1.dp)
                    .width(dividerWidth)
                    .background(RoseGold.copy(alpha = 0.85f)),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "WHERE EVERY GEM TELLS A STORY",
                fontFamily = DMSans,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 2.4.sp,
                color = Champagne.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(taglineAlpha),
            )
        }

        SparkleLottie(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(taglineAlpha),
        )
    }
}
